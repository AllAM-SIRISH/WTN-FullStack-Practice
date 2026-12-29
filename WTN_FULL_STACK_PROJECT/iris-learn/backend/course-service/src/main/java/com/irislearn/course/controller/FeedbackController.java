package com.irislearn.course.controller;

import com.irislearn.course.entity.Course;
import com.irislearn.course.entity.CourseFeedback;
import com.irislearn.course.repository.CourseFeedbackRepository;
import com.irislearn.course.repository.CourseRepository;
import com.irislearn.course.security.SecurityConfig.CurrentUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@Tag(name = "Feedback", description = "Course Ratings and Reviews")
public class FeedbackController {

    private final CourseFeedbackRepository feedbackRepo;
    private final CourseRepository courseRepo;

    public FeedbackController(CourseFeedbackRepository feedbackRepo, CourseRepository courseRepo) {
        this.feedbackRepo = feedbackRepo; this.courseRepo = courseRepo;
    }

    public record FeedbackRequest(
            @NotNull Long courseId,
            @Min(1) @Max(5) int rating,
            @Size(max = 2000) String reviewText
    ) {}

    public record FeedbackDto(Long id, Long courseId, Long studentId, String studentName,
                              int rating, String reviewText, boolean hidden, Instant createdAt) {
        static FeedbackDto from(CourseFeedback f) {
            return new FeedbackDto(f.getId(), f.getCourseId(), f.getStudentId(), f.getStudentName(),
                    f.getRating(), f.getReviewText(), f.isHidden(), f.getCreatedAt());
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @Transactional
    public ResponseEntity<FeedbackDto> submit(@Valid @RequestBody FeedbackRequest req,
                                              @AuthenticationPrincipal CurrentUser user) {
        Course course = courseRepo.findById(req.courseId()).orElseThrow();
        CourseFeedback fb = feedbackRepo.findByCourseIdAndStudentId(req.courseId(), user.userId())
                .orElseGet(CourseFeedback::new);
        fb.setCourseId(req.courseId());
        fb.setStudentId(user.userId());
        fb.setStudentName(user.fullName());
        fb.setRating(req.rating());
        fb.setReviewText(req.reviewText());
        fb = feedbackRepo.save(fb);

        List<CourseFeedback> visible = feedbackRepo.findByCourseIdAndHiddenFalseOrderByCreatedAtDesc(req.courseId());
        double avg = visible.stream().mapToInt(CourseFeedback::getRating).average().orElse(0.0);
        course.setAverageRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        course.setRatingCount(visible.size());
        courseRepo.save(course);

        return ResponseEntity.ok(FeedbackDto.from(fb));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<Map<String, Object>> byCourse(@PathVariable Long courseId) {
        Course c = courseRepo.findById(courseId).orElse(null);
        if (c == null) return ResponseEntity.notFound().build();
        var items = feedbackRepo.findByCourseIdAndHiddenFalseOrderByCreatedAtDesc(courseId)
                .stream().map(FeedbackDto::from).toList();
        return ResponseEntity.ok(Map.of(
                "averageRating", c.getAverageRating(),
                "ratingCount", c.getRatingCount(),
                "reviews", items
        ));
    }

    @PatchMapping("/{feedbackId}/visibility")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<FeedbackDto> moderate(@PathVariable Long feedbackId, @RequestParam boolean hidden) {
        CourseFeedback fb = feedbackRepo.findById(feedbackId).orElseThrow();
        fb.setHidden(hidden);
        fb = feedbackRepo.save(fb);
        Course c = courseRepo.findById(fb.getCourseId()).orElseThrow();
        List<CourseFeedback> visible = feedbackRepo.findByCourseIdAndHiddenFalseOrderByCreatedAtDesc(c.getId());
        double avg = visible.stream().mapToInt(CourseFeedback::getRating).average().orElse(0.0);
        c.setAverageRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        c.setRatingCount(visible.size());
        courseRepo.save(c);
        return ResponseEntity.ok(FeedbackDto.from(fb));
    }
}
