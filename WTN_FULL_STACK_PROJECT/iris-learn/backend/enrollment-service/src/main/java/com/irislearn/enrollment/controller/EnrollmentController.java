package com.irislearn.enrollment.controller;

import com.irislearn.enrollment.entity.Enrollment;
import com.irislearn.enrollment.repository.EnrollmentRepository;
import com.irislearn.enrollment.security.SecurityConfig.CurrentUser;
import com.irislearn.enrollment.service.EnrollmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Enrollments & Progress", description = "Course Enrollment and Learning Progress Tracking")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final EnrollmentRepository enrollRepo;

    public EnrollmentController(EnrollmentService enrollmentService, EnrollmentRepository enrollRepo) {
        this.enrollmentService = enrollmentService; this.enrollRepo = enrollRepo;
    }

    public record EnrollRequest(@NotNull Long courseId) {}

    @PostMapping("/api/enrollments")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Enrollment> enroll(@RequestBody EnrollRequest req,
                                             @AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enroll(req.courseId(), user));
    }

    @GetMapping("/api/enrollments/my-courses")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<Enrollment>> myCourses(@AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(enrollRepo.findByStudentIdOrderByEnrolledAtDesc(user.userId()));
    }

    @GetMapping("/api/enrollments/course/{courseId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<List<Enrollment>> byCourse(@PathVariable Long courseId,
                                                     @AuthenticationPrincipal CurrentUser user) {
        List<Enrollment> list = enrollRepo.findByCourseIdOrderByEnrolledAtDesc(courseId);
        if (!user.hasRole("ROLE_ADMIN") && !list.isEmpty() && !list.get(0).getInstructorId().equals(user.userId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(list);
    }

    @GetMapping("/api/enrollments/check")
    public ResponseEntity<Map<String, Object>> check(@RequestParam Long courseId, @RequestParam Long studentId,
                                                     @AuthenticationPrincipal CurrentUser user) {
        if (!user.hasRole("ROLE_ADMIN") && !user.hasRole("ROLE_INSTRUCTOR") && !user.userId().equals(studentId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        var opt = enrollRepo.findByStudentIdAndCourseId(studentId, courseId);
        return ResponseEntity.ok(Map.of(
                "enrolled", opt.isPresent(),
                "completionEligible", opt.map(Enrollment::isCompletionEligible).orElse(false),
                "status", opt.map(Enrollment::getStatus).orElse("NONE")
        ));
    }

    @GetMapping("/api/enrollments/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> adminStats() {
        return ResponseEntity.ok(Map.of(
                "totalEnrollments", enrollRepo.count(),
                "activeEnrollments", enrollRepo.countByStatus("ACTIVE"),
                "completedEnrollments", enrollRepo.countByStatus("COMPLETED")
        ));
    }

    @GetMapping("/api/enrollments/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Enrollment>> all() {
        return ResponseEntity.ok(enrollRepo.findAll());
    }

    @PostMapping("/api/progress/course/{courseId}/lessons/{lessonId}/complete")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Enrollment> completeLesson(@PathVariable Long courseId, @PathVariable Long lessonId,
                                                     @AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(enrollmentService.markLessonComplete(courseId, lessonId, user));
    }

    @GetMapping("/api/progress/course/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> progress(@PathVariable Long courseId,
                                                        @AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(enrollmentService.getProgress(courseId, user));
    }

    @PostMapping("/api/enrollments/course/{courseId}/reset")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Enrollment> resetCourse(@PathVariable Long courseId,
                                                  @AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(enrollmentService.resetEnrollment(courseId, user));
    }
}
