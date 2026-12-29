package com.irislearn.course.controller;

import com.irislearn.course.entity.*;
import com.irislearn.course.repository.*;
import com.irislearn.course.security.SecurityConfig.CurrentUser;
import com.irislearn.course.service.OutboxService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "Course Catalog, Creation, Publishing, Modules & Lessons")
public class CourseController {

    private final CourseRepository courseRepo;
    private final CourseModuleRepository moduleRepo;
    private final LessonRepository lessonRepo;
    private final CourseCategoryRepository categoryRepo;
    private final OutboxService outbox;
    private final String courseTopic;

    public CourseController(CourseRepository courseRepo, CourseModuleRepository moduleRepo,
                            LessonRepository lessonRepo, CourseCategoryRepository categoryRepo,
                            OutboxService outbox,
                            @Value("${iris.kafka.topics.course-events:iris.course.events}") String courseTopic) {
        this.courseRepo = courseRepo; this.moduleRepo = moduleRepo; this.lessonRepo = lessonRepo;
        this.categoryRepo = categoryRepo; this.outbox = outbox; this.courseTopic = courseTopic;
    }

    public record CreateCourseRequest(
            @NotBlank @Size(min = 3, max = 200) String title,
            @Size(max = 300) String subtitle,
            @NotBlank @Size(min = 10) String description,
            String learningObjectives,
            @NotBlank String category,
            @NotBlank String level,
            @Min(1) int durationHours,
            String thumbnailUrl,
            @Min(1) @Max(100) Integer passingPercentage
    ) {}

    public record ModuleRequest(@NotBlank @Size(max = 200) String title, String description, Integer orderIndex) {}
    public record LessonRequest(@NotBlank @Size(max = 200) String title, String description,
                                String lessonType, Integer durationMins, Integer orderIndex,
                                Boolean mandatory, Long contentId) {}

    public record LessonDto(Long id, Long courseId, Long moduleId, String title, String description,
                            String lessonType, int durationMins, int orderIndex, boolean mandatory, Long contentId) {
        static LessonDto from(Lesson l) {
            return new LessonDto(l.getId(), l.getCourseId(), l.getModule().getId(), l.getTitle(),
                    l.getDescription(), l.getLessonType(), l.getDurationMins(), l.getOrderIndex(),
                    l.isMandatory(), l.getContentId());
        }
    }

    public record ModuleDto(Long id, String title, String description, int orderIndex, List<LessonDto> lessons) {
        static ModuleDto from(CourseModule m) {
            return new ModuleDto(m.getId(), m.getTitle(), m.getDescription(), m.getOrderIndex(),
                    m.getLessons().stream().map(LessonDto::from).toList());
        }
    }

    public record CourseDto(Long id, String title, String slug, String subtitle, String description,
                            String learningObjectives, String category, String level, int durationHours,
                            String thumbnailUrl, Long instructorId, String instructorName, String status,
                            boolean isFree, BigDecimal price, int passingPercentage,
                            BigDecimal averageRating, int ratingCount, int moduleCount, int lessonCount,
                            Instant publishedAt, Instant createdAt) {
        static CourseDto from(Course c) {
            int lessons = c.getModules().stream().mapToInt(m -> m.getLessons().size()).sum();
            return new CourseDto(c.getId(), c.getTitle(), c.getSlug(), c.getSubtitle(), c.getDescription(),
                    c.getLearningObjectives(), c.getCategory(), c.getLevel(), c.getDurationHours(),
                    c.getThumbnailUrl(), c.getInstructorId(), c.getInstructorName(), c.getStatus(),
                    c.isFree(), c.getPrice(), c.getPassingPercentage(), c.getAverageRating(), c.getRatingCount(),
                    c.getModules().size(), lessons, c.getPublishedAt(), c.getCreatedAt());
        }
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<Page<CourseDto>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String level,
            @RequestParam(defaultValue = "false") boolean includeUnpublished,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @AuthenticationPrincipal CurrentUser user) {
        boolean allowUnpub = includeUnpublished && user != null && user.hasRole("ROLE_ADMIN");
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(courseRepo.search(allowUnpub, blankToNull(category), blankToNull(level),
                blankToNull(q), pageable).map(CourseDto::from));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CourseCategory>> categories() {
        return ResponseEntity.ok(categoryRepo.findAll());
    }

    @GetMapping("/my-courses")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseDto>> myCourses(@AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(courseRepo.findByInstructorIdOrderByCreatedAtDesc(user.userId())
                .stream().map(CourseDto::from).toList());
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> adminStats() {
        return ResponseEntity.ok(Map.of(
                "totalCourses", courseRepo.count(),
                "publishedCourses", courseRepo.countByStatus("PUBLISHED"),
                "draftCourses", courseRepo.countByStatus("DRAFT"),
                "archivedCourses", courseRepo.countByStatus("ARCHIVED")
        ));
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<CourseDto> getById(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        Course c = courseRepo.findById(id).orElse(null);
        if (c == null) return ResponseEntity.notFound().build();
        if (!"PUBLISHED".equals(c.getStatus())) {
            boolean allowed = user != null && (user.hasRole("ROLE_ADMIN") || c.getInstructorId().equals(user.userId()));
            if (!allowed) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(CourseDto.from(c));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @Transactional
    public ResponseEntity<CourseDto> create(@Valid @RequestBody CreateCourseRequest req,
                                            @AuthenticationPrincipal CurrentUser user) {
        Course c = new Course();
        c.setTitle(req.title().trim());
        c.setSlug(slugify(req.title()) + "-" + UUID.randomUUID().toString().substring(0, 6));
        c.setSubtitle(req.subtitle());
        c.setDescription(req.description().trim());
        c.setLearningObjectives(req.learningObjectives());
        c.setCategory(req.category().trim());
        c.setLevel(req.level().trim().toUpperCase());
        c.setDurationHours(req.durationHours());
        c.setThumbnailUrl(req.thumbnailUrl());
        c.setInstructorId(user.userId());
        c.setInstructorName(user.fullName());
        c.setPassingPercentage(req.passingPercentage() == null ? 60 : req.passingPercentage());
        c = courseRepo.save(c);

        outbox.enqueue(courseTopic, "COURSE_CREATED", String.valueOf(c.getId()), Map.of(
                "courseId", c.getId(), "title", c.getTitle(),
                "instructorId", c.getInstructorId(), "instructorName", c.getInstructorName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(CourseDto.from(c));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @Transactional
    public ResponseEntity<CourseDto> update(@PathVariable Long id,
                                            @Valid @RequestBody CreateCourseRequest req,
                                            @AuthenticationPrincipal CurrentUser user) {
        Course c = courseRepo.findById(id).orElseThrow();
        if (!canManage(c, user)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        c.setTitle(req.title().trim());
        c.setSubtitle(req.subtitle());
        c.setDescription(req.description().trim());
        c.setLearningObjectives(req.learningObjectives());
        c.setCategory(req.category().trim());
        c.setLevel(req.level().trim().toUpperCase());
        c.setDurationHours(req.durationHours());
        c.setThumbnailUrl(req.thumbnailUrl());
        if (req.passingPercentage() != null) c.setPassingPercentage(req.passingPercentage());
        return ResponseEntity.ok(CourseDto.from(courseRepo.save(c)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @Transactional
    public ResponseEntity<Void> archive(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        Course c = courseRepo.findById(id).orElseThrow();
        if (!canManage(c, user)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        c.setStatus("ARCHIVED");
        courseRepo.save(c);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @Transactional
    public ResponseEntity<CourseDto> publish(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        Course c = courseRepo.findById(id).orElseThrow();
        if (!canManage(c, user)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        c.setStatus("PUBLISHED");
        c.setPublishedAt(Instant.now());
        c = courseRepo.save(c);

        outbox.enqueue(courseTopic, "COURSE_PUBLISHED", String.valueOf(c.getId()), Map.of(
                "courseId", c.getId(), "title", c.getTitle(),
                "instructorId", c.getInstructorId(), "instructorName", c.getInstructorName()));
        return ResponseEntity.ok(CourseDto.from(c));
    }

    @PostMapping("/{id}/unpublish")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @Transactional
    public ResponseEntity<CourseDto> unpublish(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        Course c = courseRepo.findById(id).orElseThrow();
        if (!canManage(c, user)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        c.setStatus("DRAFT");
        return ResponseEntity.ok(CourseDto.from(courseRepo.save(c)));
    }

    @GetMapping("/{id}/modules")
    @Transactional(readOnly = true)
    public ResponseEntity<List<ModuleDto>> modules(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        Course c = courseRepo.findById(id).orElse(null);
        if (c == null) return ResponseEntity.notFound().build();
        if (!"PUBLISHED".equals(c.getStatus())) {
            boolean allowed = user != null && (user.hasRole("ROLE_ADMIN") || c.getInstructorId().equals(user.userId()));
            if (!allowed) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(moduleRepo.findByCourseIdOrderByOrderIndexAsc(id).stream().map(ModuleDto::from).toList());
    }

    @PostMapping("/{id}/modules")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @Transactional
    public ResponseEntity<ModuleDto> addModule(@PathVariable Long id,
                                               @Valid @RequestBody ModuleRequest req,
                                               @AuthenticationPrincipal CurrentUser user) {
        Course c = courseRepo.findById(id).orElseThrow();
        if (!canManage(c, user)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        CourseModule m = new CourseModule();
        m.setCourse(c);
        m.setTitle(req.title().trim());
        m.setDescription(req.description());
        m.setOrderIndex(req.orderIndex() == null ? c.getModules().size() + 1 : req.orderIndex());
        return ResponseEntity.status(HttpStatus.CREATED).body(ModuleDto.from(moduleRepo.save(m)));
    }

    @PostMapping("/{id}/modules/{moduleId}/lessons")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @Transactional
    public ResponseEntity<LessonDto> addLesson(@PathVariable Long id,
                                               @PathVariable Long moduleId,
                                               @Valid @RequestBody LessonRequest req,
                                               @AuthenticationPrincipal CurrentUser user) {
        Course c = courseRepo.findById(id).orElseThrow();
        if (!canManage(c, user)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        CourseModule m = moduleRepo.findById(moduleId).orElseThrow();
        if (!m.getCourse().getId().equals(id)) return ResponseEntity.badRequest().build();
        Lesson l = new Lesson();
        l.setCourseId(id);
        l.setModule(m);
        l.setTitle(req.title().trim());
        l.setDescription(req.description());
        l.setLessonType(req.lessonType() == null ? "VIDEO" : req.lessonType().toUpperCase());
        l.setDurationMins(req.durationMins() == null ? 15 : req.durationMins());
        l.setOrderIndex(req.orderIndex() == null ? m.getLessons().size() + 1 : req.orderIndex());
        l.setMandatory(req.mandatory() == null || req.mandatory());
        l.setContentId(req.contentId());
        return ResponseEntity.status(HttpStatus.CREATED).body(LessonDto.from(lessonRepo.save(l)));
    }

    @DeleteMapping("/{id}/lessons/{lessonId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @Transactional
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id, @PathVariable Long lessonId,
                                             @AuthenticationPrincipal CurrentUser user) {
        Course c = courseRepo.findById(id).orElseThrow();
        if (!canManage(c, user)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        lessonRepo.deleteById(lessonId);
        return ResponseEntity.noContent().build();
    }

    private boolean canManage(Course c, CurrentUser user) {
        return user.hasRole("ROLE_ADMIN") || c.getInstructorId().equals(user.userId());
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private String slugify(String title) {
        return title.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
