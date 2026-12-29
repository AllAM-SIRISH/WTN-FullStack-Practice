package com.irislearn.notification.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irislearn.notification.entity.Notification;
import com.irislearn.notification.entity.ProcessedEvent;
import com.irislearn.notification.repository.NotificationRepo;
import com.irislearn.notification.repository.ProcessedEventRepo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Kafka-driven In-App Notification Center")
public class NotificationController {

    private final NotificationRepo notifRepo;
    private final ProcessedEventRepo processedRepo;
    private final ObjectMapper mapper;

    public NotificationController(NotificationRepo notifRepo, ProcessedEventRepo processedRepo, ObjectMapper mapper) {
        this.notifRepo = notifRepo; this.processedRepo = processedRepo; this.mapper = mapper;
    }

    @KafkaListener(topics = {
            "iris.user.events", "iris.course.events", "iris.enrollment.events",
            "iris.assessment.events", "iris.certificate.events"
    }, groupId = "notification-service-group")
    @Transactional
    public void onDomainEvent(String payload) {
        try {
            JsonNode root = mapper.readTree(payload);
            String eventId = root.path("eventId").asText();
            String type = root.path("eventType").asText();
            JsonNode d = root.path("data");
            if (eventId.isBlank() || processedRepo.existsById(eventId)) return;

            switch (type) {
                case "USER_REGISTERED" -> create(d.path("userId").asLong(), type,
                        "Welcome to Iris Learn!", "Your student account is ready. Explore courses and start learning.", "USER", d.path("userId").asText());
                case "INSTRUCTOR_REGISTERED" -> create(d.path("userId").asLong(), type,
                        "Instructor Account Activated", "You can now create courses, upload lessons, and manage assessments.", "USER", d.path("userId").asText());
                case "COURSE_CREATED" -> create(d.path("instructorId").asLong(), type,
                        "Course Created", "Draft course '" + d.path("title").asText() + "' was created successfully.", "COURSE", d.path("courseId").asText());
                case "COURSE_PUBLISHED" -> create(d.path("instructorId").asLong(), type,
                        "Course Published", "Your course '" + d.path("title").asText() + "' is now live for student enrollment!", "COURSE", d.path("courseId").asText());
                case "STUDENT_ENROLLED" -> {
                    create(d.path("studentId").asLong(), type,
                            "Enrollment Confirmed", "You enrolled in '" + d.path("courseTitle").asText() + "'. Happy learning!", "COURSE", d.path("courseId").asText());
                    if (d.has("instructorId")) {
                        create(d.path("instructorId").asLong(), type,
                                "New Student Enrolled", d.path("studentName").asText() + " enrolled in '" + d.path("courseTitle").asText() + "'.", "COURSE", d.path("courseId").asText());
                    }
                }
                case "LESSON_COMPLETED" -> create(d.path("studentId").asLong(), type,
                        "Lesson Completed", "Great progress! You completed a lesson in '" + d.path("courseTitle").asText() + "'.", "COURSE", d.path("courseId").asText());
                case "ASSIGNMENT_SUBMITTED" -> {
                    create(d.path("studentId").asLong(), type,
                            "Assignment Submitted", "Your submission for '" + d.path("assignmentTitle").asText() + "' was received.", "ASSIGNMENT", d.path("assignmentId").asText());
                    if (d.has("instructorId")) {
                        create(d.path("instructorId").asLong(), type,
                                "New Assignment Submission", d.path("studentName").asText() + " submitted '" + d.path("assignmentTitle").asText() + "'.", "ASSIGNMENT", d.path("assignmentId").asText());
                    }
                }
                case "QUIZ_COMPLETED" -> create(d.path("studentId").asLong(), type,
                        d.path("passed").asBoolean() ? "Quiz Passed!" : "Quiz Attempt Recorded",
                        "You scored " + d.path("percentage").asText() + "% on '" + d.path("quizTitle").asText() + "'.", "QUIZ", d.path("quizId").asText());
                case "COURSE_COMPLETED" -> create(d.path("studentId").asLong(), type,
                        "Course Completed!", "Congratulations on completing '" + d.path("courseTitle").asText() + "'! Your certificate is being generated.", "COURSE", d.path("courseId").asText());
                case "CERTIFICATE_GENERATED" -> create(d.path("studentId").asLong(), type,
                        "Certificate Ready!", "Your certificate (" + d.path("certificateCode").asText() + ") for '" + d.path("courseTitle").asText() + "' is ready to download.", "CERTIFICATE", d.path("certificateCode").asText());
                default -> {}
            }
            processedRepo.save(new ProcessedEvent(eventId, type));
        } catch (Exception ignored) {}
    }

    @GetMapping("/my-notifications")
    public ResponseEntity<List<Notification>> my(@AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(notifRepo.findByUserIdOrderByCreatedAtDesc(user.userId()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unread(@AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(Map.of("unreadCount", notifRepo.countByUserIdAndReadFalse(user.userId())));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Notification> markRead(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        Notification n = notifRepo.findById(id).orElse(null);
        if (n == null) return ResponseEntity.notFound().build();
        if (!n.getUserId().equals(user.userId()) && !user.hasRole("ROLE_ADMIN")) return ResponseEntity.status(403).build();
        n.setRead(true);
        return ResponseEntity.ok(notifRepo.save(n));
    }

    @PostMapping("/read-all")
    @Transactional
    public ResponseEntity<Void> markAllRead(@AuthenticationPrincipal CurrentUser user) {
        var list = notifRepo.findByUserIdOrderByCreatedAtDesc(user.userId());
        list.forEach(n -> n.setRead(true));
        notifRepo.saveAll(list);
        return ResponseEntity.noContent().build();
    }

    public record CreateNotificationRequest(Long userId, String title, String message) {}

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Notification> send(@RequestBody CreateNotificationRequest req) {
        return ResponseEntity.ok(create(req.userId(), "ADMIN_NOTICE", req.title(), req.message(), "ADMIN", "0"));
    }

    private Notification create(Long userId, String type, String title, String msg, String refType, String refId) {
        Notification n = new Notification();
        n.setUserId(userId); n.setEventType(type); n.setTitle(title); n.setMessage(msg);
        n.setReferenceType(refType); n.setReferenceId(refId);
        return notifRepo.save(n);
    }

    public record CurrentUser(Long userId, String email, List<String> roles) {
        public boolean hasRole(String r) { return roles.contains(r); }
    }

    @Configuration
    @EnableMethodSecurity
    static class SecurityConfig {
        @Value("${security.jwt.secret}")
        private String jwtSecret;

        @Bean
        SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            OncePerRequestFilter filter = new OncePerRequestFilter() {
                @Override
                protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                        throws ServletException, IOException {
                    String h = req.getHeader(HttpHeaders.AUTHORIZATION);
                    if (h != null && h.startsWith("Bearer ")) {
                        try {
                            Claims cl = Jwts.parser().verifyWith(key).build().parseSignedClaims(h.substring(7)).getPayload();
                            @SuppressWarnings("unchecked")
                            List<String> roles = cl.get("roles", List.class);
                            var auths = roles == null ? List.<SimpleGrantedAuthority>of()
                                    : roles.stream().map(SimpleGrantedAuthority::new).toList();
                            SecurityContextHolder.getContext().setAuthentication(
                                    new UsernamePasswordAuthenticationToken(new CurrentUser(
                                            Long.parseLong(String.valueOf(cl.get("userId"))),
                                            cl.getSubject(),
                                            roles == null ? List.of() : roles), null, auths));
                        } catch (Exception ignored) { SecurityContextHolder.clearContext(); }
                    }
                    chain.doFilter(req, res);
                }
            };
            http.csrf(AbstractHttpConfigurer::disable)
                    .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/actuator/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                            .anyRequest().authenticated())
                    .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class);
            return http.build();
        }
    }
}
