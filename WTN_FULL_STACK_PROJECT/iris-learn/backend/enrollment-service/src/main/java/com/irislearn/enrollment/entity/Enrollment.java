package com.irislearn.enrollment.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "enrollments", uniqueConstraints = {
        @UniqueConstraint(name = "uk_enrollment_student_course", columnNames = {"student_id", "course_id"})
})
public class Enrollment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    @Column(name = "student_name", nullable = false, length = 150)
    private String studentName;
    @Column(name = "student_email", nullable = false, length = 180)
    private String studentEmail;
    @Column(name = "course_id", nullable = false)
    private Long courseId;
    @Column(name = "course_title", nullable = false, length = 200)
    private String courseTitle;
    @Column(name = "instructor_id", nullable = false)
    private Long instructorId;
    @Column(name = "instructor_name", nullable = false, length = 150)
    private String instructorName;
    @Column(nullable = false, length = 30)
    private String status = "ACTIVE";
    @Column(name = "total_lessons", nullable = false)
    private int totalLessons;
    @Column(name = "completed_lessons_count", nullable = false)
    private int completedLessonsCount;
    @Column(name = "lesson_progress_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal lessonProgressPct = BigDecimal.ZERO;
    @Column(name = "assignments_completed", nullable = false)
    private int assignmentsCompleted;
    @Column(name = "total_assignments", nullable = false)
    private int totalAssignments;
    @Column(name = "quizzes_passed", nullable = false)
    private int quizzesPassed;
    @Column(name = "total_quizzes", nullable = false)
    private int totalQuizzes;
    @Column(name = "overall_progress_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal overallProgressPct = BigDecimal.ZERO;
    @Column(name = "completion_eligible", nullable = false)
    private boolean completionEligible = false;
    @Column(name = "enrolled_at", nullable = false, updatable = false)
    private Instant enrolledAt = Instant.now();
    @Column(name = "completed_at")
    private Instant completedAt;

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public Long getInstructorId() { return instructorId; }
    public void setInstructorId(Long instructorId) { this.instructorId = instructorId; }
    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getTotalLessons() { return totalLessons; }
    public void setTotalLessons(int totalLessons) { this.totalLessons = totalLessons; }
    public int getCompletedLessonsCount() { return completedLessonsCount; }
    public void setCompletedLessonsCount(int completedLessonsCount) { this.completedLessonsCount = completedLessonsCount; }
    public BigDecimal getLessonProgressPct() { return lessonProgressPct; }
    public void setLessonProgressPct(BigDecimal lessonProgressPct) { this.lessonProgressPct = lessonProgressPct; }
    public int getAssignmentsCompleted() { return assignmentsCompleted; }
    public void setAssignmentsCompleted(int assignmentsCompleted) { this.assignmentsCompleted = assignmentsCompleted; }
    public int getTotalAssignments() { return totalAssignments; }
    public void setTotalAssignments(int totalAssignments) { this.totalAssignments = totalAssignments; }
    public int getQuizzesPassed() { return quizzesPassed; }
    public void setQuizzesPassed(int quizzesPassed) { this.quizzesPassed = quizzesPassed; }
    public int getTotalQuizzes() { return totalQuizzes; }
    public void setTotalQuizzes(int totalQuizzes) { this.totalQuizzes = totalQuizzes; }
    public BigDecimal getOverallProgressPct() { return overallProgressPct; }
    public void setOverallProgressPct(BigDecimal overallProgressPct) { this.overallProgressPct = overallProgressPct; }
    public boolean isCompletionEligible() { return completionEligible; }
    public void setCompletionEligible(boolean completionEligible) { this.completionEligible = completionEligible; }
    public Instant getEnrolledAt() { return enrolledAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
