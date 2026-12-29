package com.irislearn.assessment.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "quiz_attempts")
public class QuizAttempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "quiz_id", nullable = false)
    private Long quizId;
    @Column(name = "course_id", nullable = false)
    private Long courseId;
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    @Column(name = "student_name", nullable = false, length = 150)
    private String studentName;
    @Column(name = "started_at", nullable = false)
    private Instant startedAt = Instant.now();
    @Column(name = "submitted_at")
    private Instant submittedAt;
    @Column(name = "score_marks", nullable = false)
    private int scoreMarks = 0;
    @Column(name = "total_marks", nullable = false)
    private int totalMarks = 0;
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percentage = BigDecimal.ZERO;
    @Column(nullable = false)
    private boolean passed = false;
    @Column(nullable = false, length = 30)
    private String status = "SUBMITTED";
    @Column(name = "tab_switch_count", columnDefinition = "INTEGER DEFAULT 0")
    private Integer tabSwitchCount = 0;
    @Column(name = "question_map_json", columnDefinition = "TEXT")
    private String questionMapJson;
    @Column(name = "answers_json", columnDefinition = "TEXT")
    private String answersJson;

    public Long getId() { return id; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
    public int getScoreMarks() { return scoreMarks; }
    public void setScoreMarks(int scoreMarks) { this.scoreMarks = scoreMarks; }
    public int getTotalMarks() { return totalMarks; }
    public void setTotalMarks(int totalMarks) { this.totalMarks = totalMarks; }
    public BigDecimal getPercentage() { return percentage; }
    public void setPercentage(BigDecimal percentage) { this.percentage = percentage; }
    public boolean isPassed() { return passed; }
    public void setPassed(boolean passed) { this.passed = passed; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getTabSwitchCount() { return tabSwitchCount == null ? 0 : tabSwitchCount; }
    public void setTabSwitchCount(int tabSwitchCount) { this.tabSwitchCount = tabSwitchCount; }
    public String getQuestionMapJson() { return questionMapJson; }
    public void setQuestionMapJson(String questionMapJson) { this.questionMapJson = questionMapJson; }
    public String getAnswersJson() { return answersJson; }
    public void setAnswersJson(String answersJson) { this.answersJson = answersJson; }
}
