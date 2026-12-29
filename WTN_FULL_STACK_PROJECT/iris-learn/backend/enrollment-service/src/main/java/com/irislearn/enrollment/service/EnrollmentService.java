package com.irislearn.enrollment.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irislearn.enrollment.entity.Enrollment;
import com.irislearn.enrollment.entity.LessonProgress;
import com.irislearn.enrollment.entity.OutboxEvent;
import com.irislearn.enrollment.repository.EnrollmentRepository;
import com.irislearn.enrollment.repository.LessonProgressRepository;
import com.irislearn.enrollment.repository.OutboxEventRepository;
import com.irislearn.enrollment.security.SecurityConfig.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
public class EnrollmentService {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentService.class);

    private final EnrollmentRepository enrollRepo;
    private final LessonProgressRepository progressRepo;
    private final OutboxEventRepository outboxRepo;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;
    private final RestClient restClient;
    private final String courseUrl;
    private final String assessmentUrl;
    private final String certificateUrl;
    private final String enrollmentTopic;

    public EnrollmentService(EnrollmentRepository enrollRepo, LessonProgressRepository progressRepo,
                             OutboxEventRepository outboxRepo, KafkaTemplate<String, String> kafka,
                             ObjectMapper mapper, RestClient restClient,
                             @Value("${iris.services.course-url:http://course-service:8083}") String courseUrl,
                             @Value("${iris.services.assessment-url:http://assessment-service:8086}") String assessmentUrl,
                             @Value("${iris.services.certificate-url:http://certificate-service:8087}") String certificateUrl,
                             @Value("${iris.kafka.topics.enrollment-events:iris.enrollment.events}") String enrollmentTopic) {
        this.enrollRepo = enrollRepo; this.progressRepo = progressRepo; this.outboxRepo = outboxRepo;
        this.kafka = kafka; this.mapper = mapper; this.restClient = restClient;
        this.courseUrl = courseUrl; this.assessmentUrl = assessmentUrl;
        this.certificateUrl = certificateUrl; this.enrollmentTopic = enrollmentTopic;
    }

    @Transactional
    public Enrollment enroll(Long courseId, CurrentUser user) {
        if (enrollRepo.existsByStudentIdAndCourseId(user.userId(), courseId)) {
            throw new IllegalArgumentException("You are already enrolled in this course");
        }
        JsonNode course = fetchCourse(courseId, user.bearerToken());
        if (!"PUBLISHED".equals(course.path("status").asText())) {
            throw new SecurityException("Cannot enroll in an unpublished course");
        }
        Enrollment e = new Enrollment();
        e.setStudentId(user.userId());
        e.setStudentName(user.fullName());
        e.setStudentEmail(user.email());
        e.setCourseId(courseId);
        e.setCourseTitle(course.path("title").asText());
        e.setInstructorId(course.path("instructorId").asLong());
        e.setInstructorName(course.path("instructorName").asText());
        e.setTotalLessons(course.path("lessonCount").asInt(0));
        syncAssessmentCounts(e, user.bearerToken());
        recalculate(e);
        e = enrollRepo.save(e);

        enqueue("STUDENT_ENROLLED", String.valueOf(e.getStudentId()), Map.of(
                "enrollmentId", e.getId(), "studentId", e.getStudentId(), "studentName", e.getStudentName(),
                "courseId", e.getCourseId(), "courseTitle", e.getCourseTitle(), "instructorId", e.getInstructorId()));
        return e;
    }

    @Transactional
    public Enrollment markLessonComplete(Long courseId, Long lessonId, CurrentUser user) {
        Enrollment e = enrollRepo.findByStudentIdAndCourseId(user.userId(), courseId)
                .orElseThrow(() -> new SecurityException("Student is not enrolled in this course"));

        if (!progressRepo.existsByStudentIdAndCourseIdAndLessonId(user.userId(), courseId, lessonId)) {
            LessonProgress lp = new LessonProgress();
            lp.setEnrollmentId(e.getId());
            lp.setStudentId(user.userId());
            lp.setCourseId(courseId);
            lp.setLessonId(lessonId);
            progressRepo.save(lp);

            enqueue("LESSON_COMPLETED", String.valueOf(user.userId()), Map.of(
                    "studentId", user.userId(), "courseId", courseId,
                    "courseTitle", e.getCourseTitle(), "lessonId", lessonId));
        }

        e.setCompletedLessonsCount((int) progressRepo.countByStudentIdAndCourseId(user.userId(), courseId));
        try {
            JsonNode course = fetchCourse(courseId, user.bearerToken());
            e.setTotalLessons(course.path("lessonCount").asInt(e.getTotalLessons()));
        } catch (Exception ignored) {}
        syncAssessmentCounts(e, user.bearerToken());
        boolean justCompleted = recalculateAndEmitCompletion(e);
        e = enrollRepo.save(e);
        if (justCompleted || (e.isCompletionEligible() && "COMPLETED".equals(e.getStatus()))) {
            triggerAutoCertificate(e.getCourseId(), user.bearerToken());
        }
        return e;
    }

    @Transactional
    public Map<String, Object> getProgress(Long courseId, CurrentUser user) {
        Enrollment e = enrollRepo.findByStudentIdAndCourseId(user.userId(), courseId)
                .orElseThrow(() -> new NoSuchElementException("Enrollment not found"));
        syncAssessmentCounts(e, user.bearerToken());
        boolean justCompleted = recalculateAndEmitCompletion(e);
        e = enrollRepo.save(e);
        if (justCompleted) {
            triggerAutoCertificate(e.getCourseId(), user.bearerToken());
        }
        List<Long> completedIds = progressRepo.findByStudentIdAndCourseId(user.userId(), courseId)
                .stream().map(LessonProgress::getLessonId).toList();
        return Map.of(
                "enrollment", e,
                "completedLessonIds", completedIds,
                "formula", "Overall = 50% Videos/Lessons + 25% All Required Assignments + 25% All Required Quizzes (auto-issues certificate at 100%)"
        );
    }

    @Transactional
    public Enrollment resetEnrollment(Long courseId, CurrentUser user) {
        Enrollment e = enrollRepo.findByStudentIdAndCourseId(user.userId(), courseId)
                .orElseThrow(() -> new NoSuchElementException("Enrollment not found for this course"));

        progressRepo.deleteByStudentIdAndCourseId(user.userId(), courseId);

        // Also clear quiz attempts and assignment submissions in assessment-service
        try {
            restClient.post()
                    .uri(assessmentUrl + "/api/quizzes/course/" + courseId + "/reset-student")
                    .header(HttpHeaders.AUTHORIZATION, user.bearerToken() == null ? "" : user.bearerToken())
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.warn("Could not clear assessment history for course {}: {}", courseId, ex.getMessage());
        }

        e.setCompletedLessonsCount(0);
        e.setLessonProgressPct(BigDecimal.ZERO);
        e.setAssignmentsCompleted(0);
        e.setQuizzesPassed(0);
        e.setOverallProgressPct(BigDecimal.ZERO);
        e.setCompletionEligible(false);
        e.setStatus("ACTIVE");
        e.setCompletedAt(null);
        return enrollRepo.save(e);
    }

    @KafkaListener(topics = "${iris.kafka.topics.assessment-events:iris.assessment.events}", groupId = "enrollment-service-group")
    @Transactional
    public void onAssessmentEvent(String message) {
        try {
            JsonNode root = mapper.readTree(message);
            String type = root.path("eventType").asText();
            JsonNode data = root.path("data");
            Long studentId = data.path("studentId").asLong();
            Long courseId = data.path("courseId").asLong();
            enrollRepo.findByStudentIdAndCourseId(studentId, courseId).ifPresent(e -> {
                if ("ASSIGNMENT_SUBMITTED".equals(type)) {
                    e.setAssignmentsCompleted(data.path("completedRequiredAssignments").asInt(e.getAssignmentsCompleted() + 1));
                    e.setTotalAssignments(data.path("totalRequiredAssignments").asInt(e.getTotalAssignments()));
                } else if ("QUIZ_COMPLETED".equals(type)) {
                    e.setQuizzesPassed(data.path("passedRequiredQuizzes").asInt(e.getQuizzesPassed()));
                    e.setTotalQuizzes(data.path("totalRequiredQuizzes").asInt(e.getTotalQuizzes()));
                }
                recalculateAndEmitCompletion(e);
                enrollRepo.save(e);
            });
        } catch (Exception ex) {
            log.warn("Failed handling assessment event in enrollment-service: {}", ex.getMessage());
        }
    }

    public void recalculate(Enrollment e) {
        double lessonPct = e.getTotalLessons() <= 0 ? 100.0
                : Math.min(100.0, (e.getCompletedLessonsCount() * 100.0) / e.getTotalLessons());
        double assignPct = e.getTotalAssignments() <= 0 ? 100.0
                : Math.min(100.0, (e.getAssignmentsCompleted() * 100.0) / e.getTotalAssignments());
        double quizPct = e.getTotalQuizzes() <= 0 ? 100.0
                : Math.min(100.0, (e.getQuizzesPassed() * 100.0) / e.getTotalQuizzes());

        double wLesson = e.getTotalLessons() > 0 ? 50.0 : 0.0;
        double wAssign = e.getTotalAssignments() > 0 ? 25.0 : 0.0;
        double wQuiz = e.getTotalQuizzes() > 0 ? 25.0 : 0.0;
        double totalWeight = wLesson + wAssign + wQuiz;
        double overall = totalWeight == 0 ? 0.0 : (lessonPct * wLesson + assignPct * wAssign + quizPct * wQuiz) / totalWeight;

        e.setLessonProgressPct(BigDecimal.valueOf(lessonPct).setScale(2, RoundingMode.HALF_UP));
        e.setOverallProgressPct(BigDecimal.valueOf(overall).setScale(2, RoundingMode.HALF_UP));
        boolean eligible = (e.getTotalLessons() == 0 || e.getCompletedLessonsCount() >= e.getTotalLessons())
                && e.getAssignmentsCompleted() >= e.getTotalAssignments()
                && e.getQuizzesPassed() >= e.getTotalQuizzes()
                && totalWeight > 0;
        e.setCompletionEligible(eligible);
    }

    private boolean recalculateAndEmitCompletion(Enrollment e) {
        boolean wasCompleted = "COMPLETED".equals(e.getStatus());
        recalculate(e);
        if (!e.isCompletionEligible() && wasCompleted) {
            // New required assessments/lessons were added; revert until all are satisfied
            e.setStatus("ACTIVE");
            e.setCompletedAt(null);
            return false;
        }
        if (e.isCompletionEligible() && !wasCompleted) {
            e.setStatus("COMPLETED");
            e.setCompletedAt(Instant.now());
            enqueue("COURSE_COMPLETED", String.valueOf(e.getStudentId()), Map.of(
                    "enrollmentId", e.getId(),
                    "studentId", e.getStudentId(),
                    "studentName", e.getStudentName(),
                    "courseId", e.getCourseId(),
                    "courseTitle", e.getCourseTitle(),
                    "instructorName", e.getInstructorName(),
                    "completionScore", e.getOverallProgressPct()
            ));
            return true;
        }
        return false;
    }

    private void triggerAutoCertificate(Long courseId, String bearer) {
        if (bearer == null || bearer.isBlank()) return;
        try {
            restClient.post()
                    .uri(certificateUrl + "/api/certificates/generate/" + courseId)
                    .header(HttpHeaders.AUTHORIZATION, bearer)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Auto-generated certificate for courseId={}", courseId);
        } catch (Exception ex) {
            log.warn("Auto-certificate REST trigger deferred for course {}: {}", courseId, ex.getMessage());
        }
    }

    private JsonNode fetchCourse(Long courseId, String bearer) {
        String json = restClient.get()
                .uri(courseUrl + "/api/courses/" + courseId)
                .header(HttpHeaders.AUTHORIZATION, bearer == null ? "" : bearer)
                .retrieve().body(String.class);
        try { return mapper.readTree(json); } catch (Exception ex) { throw new IllegalStateException("Bad course response", ex); }
    }

    private void syncAssessmentCounts(Enrollment e, String bearer) {
        try {
            String json = restClient.get()
                    .uri(assessmentUrl + "/api/quizzes/summary/course/" + e.getCourseId() + "/student/" + e.getStudentId())
                    .header(HttpHeaders.AUTHORIZATION, bearer == null ? "" : bearer)
                    .retrieve().body(String.class);
            JsonNode n = mapper.readTree(json);
            e.setTotalAssignments(n.path("totalRequiredAssignments").asInt(e.getTotalAssignments()));
            e.setAssignmentsCompleted(n.path("completedRequiredAssignments").asInt(e.getAssignmentsCompleted()));
            e.setTotalQuizzes(n.path("totalRequiredQuizzes").asInt(e.getTotalQuizzes()));
            e.setQuizzesPassed(n.path("passedRequiredQuizzes").asInt(e.getQuizzesPassed()));
        } catch (Exception ignored) {
            // Assessment service may be temporarily unavailable; preserve existing tracked counts
        }
    }

    private void enqueue(String eventType, String key, Map<String, Object> data) {
        try {
            String eventId = UUID.randomUUID().toString();
            OutboxEvent ev = new OutboxEvent();
            ev.setEventId(eventId); ev.setTopic(enrollmentTopic); ev.setEventType(eventType);
            ev.setAggregateKey(key);
            ev.setPayloadJson(mapper.writeValueAsString(Map.of(
                    "eventId", eventId, "eventType", eventType,
                    "timestamp", Instant.now().toString(), "data", data)));
            outboxRepo.save(ev);
        } catch (Exception ex) { throw new IllegalStateException(ex); }
    }

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void relay() {
        for (OutboxEvent ev : outboxRepo.findTop50ByPublishedFalseOrderByCreatedAtAsc()) {
            if (ev.getRetryCount() >= 10) continue;
            try {
                kafka.send(ev.getTopic(), ev.getAggregateKey(), ev.getPayloadJson()).get();
                ev.setPublished(true); ev.setPublishedAt(Instant.now()); outboxRepo.save(ev);
            } catch (Exception ex) {
                ev.setRetryCount(ev.getRetryCount() + 1); outboxRepo.save(ev);
            }
        }
    }
}
