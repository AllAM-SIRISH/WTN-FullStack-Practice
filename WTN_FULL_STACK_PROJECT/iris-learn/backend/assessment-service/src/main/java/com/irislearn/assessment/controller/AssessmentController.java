package com.irislearn.assessment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.irislearn.assessment.entity.*;
import com.irislearn.assessment.repository.*;
import com.irislearn.assessment.security.SecurityConfig.CurrentUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@Tag(name = "Assessments", description = "Assignments, Submissions, Quizzes & Auto-Grading")
public class AssessmentController {

    private final AssignmentRepository assignRepo;
    private final AssignmentSubmissionRepository subRepo;
    private final QuizRepository quizRepo;
    private final QuizAttemptRepository attemptRepo;
    private final OutboxEventRepository outboxRepo;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;
    private final Path storageDir;
    private final String topic;

    public AssessmentController(AssignmentRepository assignRepo, AssignmentSubmissionRepository subRepo,
                                QuizRepository quizRepo, QuizAttemptRepository attemptRepo,
                                OutboxEventRepository outboxRepo, KafkaTemplate<String, String> kafka,
                                ObjectMapper mapper,
                                @Value("${iris.storage.assignments-dir:./storage/assignments}") String dir,
                                @Value("${iris.kafka.topics.assessment-events:iris.assessment.events}") String topic) {
        this.assignRepo = assignRepo; this.subRepo = subRepo; this.quizRepo = quizRepo;
        this.attemptRepo = attemptRepo; this.outboxRepo = outboxRepo; this.kafka = kafka;
        this.mapper = mapper; this.storageDir = Path.of(dir).toAbsolutePath().normalize(); this.topic = topic;
    }

    public record CreateAssignmentRequest(@NotNull Long courseId, @NotBlank String title,
                                          @NotBlank String description, Instant deadline,
                                          @Min(1) int maxMarks, String allowedFileTypes, Boolean required) {}
    public record GradeRequest(@Min(0) int marksAwarded, String feedback) {}
    public record CreateQuizRequest(@NotNull Long courseId, @NotBlank String title, String description,
                                    @Min(1) int durationMinutes, @Min(1) @Max(100) int passingPercentage,
                                    Boolean required) {}
    public record AddQuestionRequest(@NotBlank String questionText, @NotBlank String optionA,
                                     @NotBlank String optionB, @NotBlank String optionC, @NotBlank String optionD,
                                     @Pattern(regexp = "[ABCD]") String correctOption, @Min(1) int marks) {}
    public record QuizSubmitRequest(
            @NotNull Map<String, String> answers,
            Long attemptId,
            Integer tabSwitchCount
    ) {}

    // ---------------- ASSIGNMENTS ----------------

    @PostMapping("/api/assignments")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<Assignment> createAssignment(@Valid @RequestBody CreateAssignmentRequest req,
                                                       @AuthenticationPrincipal CurrentUser user) {
        Assignment a = new Assignment();
        a.setCourseId(req.courseId()); a.setInstructorId(user.userId());
        a.setTitle(req.title().trim()); a.setDescription(req.description().trim());
        a.setDeadline(req.deadline()); a.setMaxMarks(req.maxMarks());
        if (req.allowedFileTypes() != null && !req.allowedFileTypes().isBlank())
            a.setAllowedFileTypes(req.allowedFileTypes().toLowerCase());
        a.setRequired(req.required() == null || req.required());
        return ResponseEntity.status(HttpStatus.CREATED).body(assignRepo.save(a));
    }

    @GetMapping("/api/assignments/course/{courseId}")
    public ResponseEntity<List<Assignment>> listAssignments(@PathVariable Long courseId) {
        return ResponseEntity.ok(assignRepo.findByCourseIdOrderByCreatedAtAsc(courseId));
    }

    @PostMapping(value = "/api/assignments/{id}/submit", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_JSON_VALUE})
    @PreAuthorize("hasRole('STUDENT')")
    @Transactional
    public ResponseEntity<?> submitAssignment(
            @PathVariable Long id,
            @RequestParam(required = false) String submissionText,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @AuthenticationPrincipal CurrentUser user) throws IOException {
        Assignment a = assignRepo.findById(id).orElseThrow();
        AssignmentSubmission sub = subRepo.findByAssignmentIdAndStudentId(id, user.userId())
                .orElseGet(AssignmentSubmission::new);
        sub.setAssignmentId(id); sub.setCourseId(a.getCourseId());
        sub.setStudentId(user.userId()); sub.setStudentName(user.fullName());
        sub.setSubmissionText(submissionText);
        sub.setSubmittedAt(Instant.now());
        sub.setLateSubmission(a.getDeadline() != null && Instant.now().isAfter(a.getDeadline()));
        sub.setStatus(sub.isLateSubmission() ? "LATE" : "SUBMITTED");

        if (file != null && !file.isEmpty() && file.getOriginalFilename() != null) {
            String clean = Path.of(file.getOriginalFilename()).getFileName().toString();
            int dot = clean.lastIndexOf('.');
            String ext = dot >= 0 ? clean.substring(dot + 1).toLowerCase() : "";
            Set<String> allowed = Arrays.stream(a.getAllowedFileTypes().split(","))
                    .map(String::trim).collect(Collectors.toSet());
            if (!allowed.contains(ext)) {
                return ResponseEntity.badRequest().body(Map.of("message", "File type not allowed: " + ext));
            }
            Files.createDirectories(storageDir);
            String stored = "a" + id + "-s" + user.userId() + "-" + UUID.randomUUID() + "." + ext;
            Path target = storageDir.resolve(stored).normalize();
            if (!target.startsWith(storageDir)) return ResponseEntity.badRequest().build();
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            sub.setOriginalFilename(clean);
            sub.setStoragePath(target.toString());
        }
        sub = subRepo.save(sub);

        long totalReq = assignRepo.countByCourseIdAndRequiredTrue(a.getCourseId());
        long completedReq = subRepo.findByCourseIdAndStudentId(a.getCourseId(), user.userId()).stream()
                .map(AssignmentSubmission::getAssignmentId).distinct().count();
        enqueue("ASSIGNMENT_SUBMITTED", String.valueOf(user.userId()), Map.of(
                "assignmentId", id, "assignmentTitle", a.getTitle(),
                "courseId", a.getCourseId(), "instructorId", a.getInstructorId(),
                "studentId", user.userId(), "studentName", user.fullName(),
                "totalRequiredAssignments", totalReq, "completedRequiredAssignments", completedReq));
        return ResponseEntity.ok(sub);
    }

    @GetMapping("/api/assignments/{id}/submissions")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<List<AssignmentSubmission>> submissions(@PathVariable Long id,
                                                                  @AuthenticationPrincipal CurrentUser user) {
        Assignment a = assignRepo.findById(id).orElseThrow();
        if (!user.hasRole("ROLE_ADMIN") && !a.getInstructorId().equals(user.userId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(subRepo.findByAssignmentIdOrderBySubmittedAtDesc(id));
    }

    @GetMapping("/api/assignments/{id}/my-submission")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> mySubmission(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        return subRepo.findByAssignmentIdAndStudentId(id, user.userId())
                .map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/api/assignments/submissions/{submissionId}/download")
    public ResponseEntity<Resource> downloadSubmission(@PathVariable Long submissionId,
                                                       @AuthenticationPrincipal CurrentUser user) throws IOException {
        AssignmentSubmission sub = subRepo.findById(submissionId).orElse(null);
        if (sub == null || sub.getStoragePath() == null) return ResponseEntity.notFound().build();
        Assignment a = assignRepo.findById(sub.getAssignmentId()).orElse(null);
        boolean authorized = user.hasRole("ROLE_ADMIN")
                || sub.getStudentId().equals(user.userId())
                || (a != null && a.getInstructorId().equals(user.userId()));
        if (!authorized) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        Path file = Path.of(sub.getStoragePath()).normalize();
        if (!file.startsWith(storageDir) || !Files.exists(file)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + sub.getOriginalFilename() + "\"")
                .body(new UrlResource(file.toUri()));
    }

    @PatchMapping("/api/assignments/submissions/{submissionId}/grade")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<AssignmentSubmission> grade(@PathVariable Long submissionId,
                                                      @Valid @RequestBody GradeRequest req,
                                                      @AuthenticationPrincipal CurrentUser user) {
        AssignmentSubmission sub = subRepo.findById(submissionId).orElseThrow();
        Assignment a = assignRepo.findById(sub.getAssignmentId()).orElseThrow();
        if (!user.hasRole("ROLE_ADMIN") && !a.getInstructorId().equals(user.userId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        sub.setMarksAwarded(Math.min(req.marksAwarded(), a.getMaxMarks()));
        sub.setInstructorFeedback(req.feedback());
        sub.setStatus("GRADED");
        sub.setReviewedAt(Instant.now());
        return ResponseEntity.ok(subRepo.save(sub));
    }

    // ---------------- QUIZZES ----------------

    @PostMapping("/api/quizzes")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public ResponseEntity<Map<String, Object>> createQuiz(@Valid @RequestBody CreateQuizRequest req,
                                                          @AuthenticationPrincipal CurrentUser user) {
        Quiz q = new Quiz();
        q.setCourseId(req.courseId()); q.setInstructorId(user.userId());
        q.setTitle(req.title().trim()); q.setDescription(req.description());
        q.setDurationMinutes(req.durationMinutes()); q.setPassingPercentage(req.passingPercentage());
        q.setRequired(req.required() == null || req.required());
        return ResponseEntity.status(HttpStatus.CREATED).body(toQuizDto(quizRepo.save(q), true));
    }

    @PostMapping("/api/quizzes/{id}/questions")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @Transactional
    public ResponseEntity<Map<String, Object>> addQuestion(@PathVariable Long id,
                                                           @Valid @RequestBody AddQuestionRequest req,
                                                           @AuthenticationPrincipal CurrentUser user) {
        Quiz q = quizRepo.findById(id).orElseThrow();
        if (!user.hasRole("ROLE_ADMIN") && !q.getInstructorId().equals(user.userId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        QuizQuestion qq = new QuizQuestion();
        qq.setQuiz(q); qq.setQuestionText(req.questionText().trim());
        qq.setOptionA(req.optionA()); qq.setOptionB(req.optionB());
        qq.setOptionC(req.optionC()); qq.setOptionD(req.optionD());
        qq.setCorrectOption(req.correctOption()); qq.setMarks(req.marks());
        qq.setOrderIndex(q.getQuestions().size() + 1);
        q.getQuestions().add(qq);
        return ResponseEntity.status(HttpStatus.CREATED).body(toQuizDto(quizRepo.save(q), true));
    }

    @GetMapping("/api/quizzes/course/{courseId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<Map<String, Object>>> listQuizzes(@PathVariable Long courseId,
                                                                 @AuthenticationPrincipal CurrentUser user) {
        boolean showKeys = user.hasRole("ROLE_INSTRUCTOR") || user.hasRole("ROLE_ADMIN");
        return ResponseEntity.ok(quizRepo.findByCourseIdOrderByIdAsc(courseId)
                .stream().map(q -> toQuizDto(q, showKeys)).toList());
    }

    @GetMapping("/api/quizzes/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getQuiz(@PathVariable Long id,
                                                       @AuthenticationPrincipal CurrentUser user) {
        Quiz q = quizRepo.findById(id).orElse(null);
        if (q == null) return ResponseEntity.notFound().build();
        boolean showKeys = user.hasRole("ROLE_ADMIN") || q.getInstructorId().equals(user.userId());
        return ResponseEntity.ok(toQuizDto(q, showKeys));
    }

    @PostMapping("/api/quizzes/{id}/start")
    @PreAuthorize("hasRole('STUDENT')")
    @Transactional
    public ResponseEntity<Map<String, Object>> startQuiz(@PathVariable Long id,
                                                         @AuthenticationPrincipal CurrentUser user) {
        Quiz q = quizRepo.findById(id).orElseThrow();
        List<QuizQuestion> pool = new ArrayList<>(q.getQuestions());
        if (pool.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Quiz has no questions yet"));
        }

        // Track previously seen question IDs so retakes prefer unseen questions first
        Set<Long> seenIds = new HashSet<>();
        for (QuizAttempt prev : attemptRepo.findByQuizIdAndStudentIdOrderByStartedAtDesc(id, user.userId())) {
            if (prev.getQuestionMapJson() != null) {
                try {
                    Map<?, ?> map = mapper.readValue(prev.getQuestionMapJson(), Map.class);
                    for (Object k : map.keySet()) {
                        seenIds.add(Long.parseLong(String.valueOf(k)));
                    }
                } catch (Exception ignored) {}
            }
        }

        List<QuizQuestion> unseen = pool.stream().filter(x -> !seenIds.contains(x.getId())).collect(Collectors.toCollection(ArrayList::new));
        List<QuizQuestion> seen = pool.stream().filter(x -> seenIds.contains(x.getId())).collect(Collectors.toCollection(ArrayList::new));
        Collections.shuffle(unseen);
        Collections.shuffle(seen);

        List<QuizQuestion> ordered = new ArrayList<>();
        ordered.addAll(unseen);
        ordered.addAll(seen);

        int drawCount = pool.size() > 15 ? 10 : pool.size();
        List<QuizQuestion> selected = ordered.subList(0, Math.min(drawCount, ordered.size()));

        Map<String, String> correctShuffledMap = new LinkedHashMap<>();
        List<Map<String, Object>> renderedQuestions = new ArrayList<>();
        List<String> letters = List.of("A", "B", "C", "D");

        int idx = 1;
        for (QuizQuestion qq : selected) {
            List<Map.Entry<String, String>> opts = new ArrayList<>(List.of(
                    Map.entry("A", qq.getOptionA()),
                    Map.entry("B", qq.getOptionB()),
                    Map.entry("C", qq.getOptionC()),
                    Map.entry("D", qq.getOptionD())
            ));
            Collections.shuffle(opts);

            Map<String, Object> qDto = new LinkedHashMap<>();
            qDto.put("id", qq.getId());
            qDto.put("orderIndex", idx++);
            qDto.put("questionText", qq.getQuestionText());
            qDto.put("marks", qq.getMarks());

            for (int i = 0; i < 4; i++) {
                String shownLetter = letters.get(i);
                Map.Entry<String, String> orig = opts.get(i);
                qDto.put("option" + shownLetter, orig.getValue());
                if (orig.getKey().equalsIgnoreCase(qq.getCorrectOption())) {
                    correctShuffledMap.put(String.valueOf(qq.getId()), shownLetter);
                }
            }
            renderedQuestions.add(qDto);
        }

        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuizId(id);
        attempt.setCourseId(q.getCourseId());
        attempt.setStudentId(user.userId());
        attempt.setStudentName(user.fullName());
        attempt.setStatus("IN_PROGRESS");
        attempt.setTotalMarks(selected.stream().mapToInt(QuizQuestion::getMarks).sum());
        try {
            attempt.setQuestionMapJson(mapper.writeValueAsString(correctShuffledMap));
        } catch (Exception ignored) {}
        attempt = attemptRepo.save(attempt);

        int previousAttempts = Math.max(0, attemptRepo.findByQuizIdAndStudentIdOrderByStartedAtDesc(id, user.userId()).size() - 1);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("attemptId", attempt.getId());
        resp.put("id", q.getId());
        resp.put("courseId", q.getCourseId());
        resp.put("title", q.getTitle());
        resp.put("description", q.getDescription() == null ? "" : q.getDescription());
        resp.put("durationMinutes", q.getDurationMinutes());
        resp.put("passingPercentage", q.getPassingPercentage());
        resp.put("attemptNumber", previousAttempts + 1);
        resp.put("questions", renderedQuestions);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/api/quizzes/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    @Transactional
    public ResponseEntity<QuizAttempt> submitQuiz(@PathVariable Long id,
                                                  @Valid @RequestBody QuizSubmitRequest req,
                                                  @AuthenticationPrincipal CurrentUser user) {
        Quiz q = quizRepo.findById(id).orElseThrow();
        QuizAttempt attempt = null;
        if (req.attemptId() != null) {
            attempt = attemptRepo.findById(req.attemptId()).orElse(null);
            if (attempt != null && !attempt.getStudentId().equals(user.userId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }
        if (attempt == null) {
            attempt = new QuizAttempt();
            attempt.setQuizId(id);
            attempt.setCourseId(q.getCourseId());
            attempt.setStudentId(user.userId());
            attempt.setStudentName(user.fullName());
        }

        int score = 0;
        int total = 0;
        Map<String, QuizQuestion> qById = q.getQuestions().stream()
                .collect(Collectors.toMap(x -> String.valueOf(x.getId()), x -> x));

        if (attempt.getQuestionMapJson() != null && !attempt.getQuestionMapJson().isBlank()) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, String> shuffledKeyMap = mapper.readValue(attempt.getQuestionMapJson(), Map.class);
                for (Map.Entry<String, String> entry : shuffledKeyMap.entrySet()) {
                    QuizQuestion qq = qById.get(entry.getKey());
                    int marks = qq == null ? 2 : qq.getMarks();
                    total += marks;
                    String submitted = req.answers().get(entry.getKey());
                    if (submitted != null && submitted.trim().equalsIgnoreCase(entry.getValue())) {
                        score += marks;
                    }
                }
            } catch (Exception ignored) {}
        } else {
            for (QuizQuestion qq : q.getQuestions()) {
                total += qq.getMarks();
                String ans = req.answers().get(String.valueOf(qq.getId()));
                if (ans != null && ans.trim().equalsIgnoreCase(qq.getCorrectOption())) {
                    score += qq.getMarks();
                }
            }
        }

        double pct = total == 0 ? 100.0 : (score * 100.0) / total;
        boolean passed = pct >= q.getPassingPercentage();

        attempt.setSubmittedAt(Instant.now());
        attempt.setScoreMarks(score);
        attempt.setTotalMarks(total);
        attempt.setPercentage(BigDecimal.valueOf(pct).setScale(2, RoundingMode.HALF_UP));
        attempt.setPassed(passed);
        attempt.setTabSwitchCount(req.tabSwitchCount() == null ? 0 : Math.max(0, req.tabSwitchCount()));
        attempt.setStatus(attempt.getTabSwitchCount() >= 3 ? "AUTO_SUBMITTED_TAB_SWITCH" : "SUBMITTED");
        try { attempt.setAnswersJson(mapper.writeValueAsString(req.answers())); } catch (Exception ignored) {}
        attempt = attemptRepo.save(attempt);

        long totalReqQuizzes = quizRepo.countByCourseIdAndRequiredTrue(q.getCourseId());
        long passedReqQuizzes = attemptRepo.findByCourseIdAndStudentId(q.getCourseId(), user.userId()).stream()
                .filter(QuizAttempt::isPassed).map(QuizAttempt::getQuizId).distinct().count();
        enqueue("QUIZ_COMPLETED", String.valueOf(user.userId()), Map.of(
                "quizId", id, "quizTitle", q.getTitle(), "courseId", q.getCourseId(),
                "studentId", user.userId(), "percentage", attempt.getPercentage(), "passed", passed,
                "totalRequiredQuizzes", totalReqQuizzes, "passedRequiredQuizzes", passedReqQuizzes));
        return ResponseEntity.ok(attempt);
    }

    @PostMapping("/api/quizzes/course/{courseId}/reset-student")
    @PreAuthorize("hasRole('STUDENT')")
    @Transactional
    public ResponseEntity<Map<String, Object>> resetStudentAssessments(@PathVariable Long courseId,
                                                                       @AuthenticationPrincipal CurrentUser user) {
        var attempts = attemptRepo.findByCourseIdAndStudentId(courseId, user.userId());
        int removedAttempts = attempts.size();
        attemptRepo.deleteAll(attempts);
        var subs = subRepo.findByCourseIdAndStudentId(courseId, user.userId());
        int removedSubs = subs.size();
        subRepo.deleteAll(subs);
        return ResponseEntity.ok(Map.of(
                "courseId", courseId,
                "clearedQuizAttempts", removedAttempts,
                "clearedAssignmentSubmissions", removedSubs
        ));
    }

    @GetMapping("/api/quizzes/{id}/my-attempts")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<QuizAttempt>> myAttempts(@PathVariable Long id,
                                                        @AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(attemptRepo.findByQuizIdAndStudentIdOrderByStartedAtDesc(id, user.userId()));
    }

    @GetMapping("/api/quizzes/summary/course/{courseId}/student/{studentId}")
    public ResponseEntity<Map<String, Object>> summary(@PathVariable Long courseId, @PathVariable Long studentId,
                                                       @AuthenticationPrincipal CurrentUser user) {
        if (!user.hasRole("ROLE_ADMIN") && !user.hasRole("ROLE_INSTRUCTOR") && !user.userId().equals(studentId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        long totalReqA = assignRepo.countByCourseIdAndRequiredTrue(courseId);
        long completedA = subRepo.findByCourseIdAndStudentId(courseId, studentId).stream()
                .map(AssignmentSubmission::getAssignmentId).distinct().count();
        long totalReqQ = quizRepo.countByCourseIdAndRequiredTrue(courseId);
        long passedQ = attemptRepo.findByCourseIdAndStudentId(courseId, studentId).stream()
                .filter(QuizAttempt::isPassed).map(QuizAttempt::getQuizId).distinct().count();
        return ResponseEntity.ok(Map.of(
                "totalRequiredAssignments", totalReqA,
                "completedRequiredAssignments", completedA,
                "totalRequiredQuizzes", totalReqQ,
                "passedRequiredQuizzes", passedQ
        ));
    }

    private Map<String, Object> toQuizDto(Quiz q, boolean includeCorrectAnswer) {
        List<Map<String, Object>> qs = q.getQuestions().stream().map(qq -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", qq.getId()); m.put("questionText", qq.getQuestionText());
            m.put("optionA", qq.getOptionA()); m.put("optionB", qq.getOptionB());
            m.put("optionC", qq.getOptionC()); m.put("optionD", qq.getOptionD());
            m.put("marks", qq.getMarks()); m.put("orderIndex", qq.getOrderIndex());
            if (includeCorrectAnswer) m.put("correctOption", qq.getCorrectOption());
            return m;
        }).toList();
        return Map.of(
                "id", q.getId(), "courseId", q.getCourseId(), "title", q.getTitle(),
                "description", q.getDescription() == null ? "" : q.getDescription(),
                "durationMinutes", q.getDurationMinutes(),
                "passingPercentage", q.getPassingPercentage(),
                "required", q.isRequired(), "questions", qs
        );
    }

    private void enqueue(String eventType, String key, Map<String, Object> data) {
        try {
            String eventId = UUID.randomUUID().toString();
            OutboxEvent ev = new OutboxEvent();
            ev.setEventId(eventId); ev.setTopic(topic); ev.setEventType(eventType);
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
