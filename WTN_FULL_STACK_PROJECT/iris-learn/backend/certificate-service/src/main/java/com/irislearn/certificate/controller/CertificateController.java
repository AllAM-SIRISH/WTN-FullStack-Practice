package com.irislearn.certificate.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irislearn.certificate.entity.Certificate;
import com.irislearn.certificate.entity.ProcessedEvent;
import com.irislearn.certificate.repository.CertificateRepository;
import com.irislearn.certificate.repository.ProcessedRepo;
import com.irislearn.certificate.service.PdfCertificateGenerator;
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
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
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
import org.springframework.web.client.RestClient;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/certificates")
@Tag(name = "Certificates", description = "PDF Certificate Generation, Downloads & Verification")
public class CertificateController {

    private final CertificateRepository certRepo;
    private final ProcessedRepo processedRepo;
    private final PdfCertificateGenerator pdfGen;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;
    private final RestClient restClient;
    private final String enrollmentUrl;
    private final String certTopic;
    private final Path certDir;

    public CertificateController(CertificateRepository certRepo, ProcessedRepo processedRepo,
                                 PdfCertificateGenerator pdfGen, KafkaTemplate<String, String> kafka,
                                 ObjectMapper mapper,
                                 @Value("${iris.services.enrollment-url:http://enrollment-service:8084}") String enrollmentUrl,
                                 @Value("${iris.kafka.topics.certificate-events:iris.certificate.events}") String certTopic,
                                 @Value("${iris.storage.certificates-dir:./storage/certificates}") String certDir) {
        this.certRepo = certRepo; this.processedRepo = processedRepo; this.pdfGen = pdfGen;
        this.kafka = kafka; this.mapper = mapper; this.restClient = RestClient.create();
        this.enrollmentUrl = enrollmentUrl; this.certTopic = certTopic;
        this.certDir = Path.of(certDir).toAbsolutePath().normalize();
    }

    @KafkaListener(topics = "${iris.kafka.topics.enrollment-events:iris.enrollment.events}", groupId = "certificate-service-group")
    @Transactional
    public void onCourseCompleted(String message) {
        try {
            JsonNode root = mapper.readTree(message);
            String eventId = root.path("eventId").asText();
            String type = root.path("eventType").asText();
            if (eventId.isBlank() || processedRepo.existsById(eventId)) return;
            if ("COURSE_COMPLETED".equals(type)) {
                JsonNode d = root.path("data");
                issueIfAbsent(
                        d.path("studentId").asLong(),
                        d.path("studentName").asText(),
                        d.path("courseId").asLong(),
                        d.path("courseTitle").asText(),
                        d.path("instructorName").asText(),
                        new BigDecimal(d.path("completionScore").asText("100.00"))
                );
            }
            processedRepo.save(new ProcessedEvent(eventId, type));
        } catch (Exception ignored) {}
    }

    @PostMapping("/generate/{courseId}")
    @Transactional
    public ResponseEntity<?> generateOnDemand(@PathVariable Long courseId,
                                              @AuthenticationPrincipal CurrentUser user) {
        try {
            String json = restClient.get()
                    .uri(enrollmentUrl + "/api/progress/course/" + courseId)
                    .header(HttpHeaders.AUTHORIZATION, user.bearerToken())
                    .retrieve().body(String.class);
            JsonNode enroll = mapper.readTree(json).path("enrollment");
            if (!enroll.path("completionEligible").asBoolean(false)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "message", "Course requirements are not yet complete. Complete all mandatory lessons, assignments, and quizzes first."));
            }
            Certificate cert = issueIfAbsent(
                    user.userId(), user.fullName(), courseId,
                    enroll.path("courseTitle").asText("Course #" + courseId),
                    enroll.path("instructorName").asText("Instructor"),
                    new BigDecimal(enroll.path("overallProgressPct").asText("100.00")));
            return ResponseEntity.ok(cert);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", ex.getMessage()));
        }
    }

    @GetMapping("/my-certificates")
    public ResponseEntity<List<Certificate>> myCertificates(@AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(certRepo.findByStudentIdOrderByIssueDateDesc(user.userId()));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id,
                                             @AuthenticationPrincipal CurrentUser user) throws IOException {
        Certificate c = certRepo.findById(id).orElse(null);
        if (c == null) return ResponseEntity.notFound().build();
        if (!user.hasRole("ROLE_ADMIN") && !c.getStudentId().equals(user.userId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Path file = Path.of(c.getPdfPath()).normalize();
        if (!file.startsWith(certDir) || !Files.exists(file)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + c.getCertificateCode() + ".pdf\"")
                .body(new UrlResource(file.toUri()));
    }

    @GetMapping("/verify/{certificateCode}")
    public ResponseEntity<?> verify(@PathVariable String certificateCode) {
        return certRepo.findByCertificateCode(certificateCode)
                .<ResponseEntity<?>>map(c -> ResponseEntity.ok(Map.of(
                        "valid", true,
                        "certificateCode", c.getCertificateCode(),
                        "studentName", c.getStudentName(),
                        "courseTitle", c.getCourseTitle(),
                        "instructorName", c.getInstructorName(),
                        "completionScore", c.getCompletionScore(),
                        "issueDate", c.getIssueDate()
                )))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "valid", false, "message", "No certificate found with ID: " + certificateCode)));
    }

    private Certificate issueIfAbsent(Long studentId, String studentName, Long courseId,
                                      String courseTitle, String instructorName, BigDecimal score) {
        return certRepo.findByStudentIdAndCourseId(studentId, courseId).orElseGet(() -> {
            String code = "IRIS-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            LocalDate today = LocalDate.now();
            String pdfPath = pdfGen.generate(code, studentName, courseTitle, instructorName, score, today);
            Certificate c = new Certificate();
            c.setCertificateCode(code); c.setStudentId(studentId); c.setStudentName(studentName);
            c.setCourseId(courseId); c.setCourseTitle(courseTitle); c.setInstructorName(instructorName);
            c.setCompletionScore(score); c.setIssueDate(today); c.setPdfPath(pdfPath);
            c = certRepo.save(c);
            try {
                String payload = mapper.writeValueAsString(Map.of(
                        "eventId", UUID.randomUUID().toString(),
                        "eventType", "CERTIFICATE_GENERATED",
                        "timestamp", Instant.now().toString(),
                        "data", Map.of(
                                "certificateId", c.getId(), "certificateCode", code,
                                "studentId", studentId, "courseId", courseId, "courseTitle", courseTitle)));
                kafka.send(certTopic, String.valueOf(studentId), payload);
            } catch (Exception ignored) {}
            return c;
        });
    }

    public record CurrentUser(Long userId, String email, String fullName, List<String> roles, String bearerToken) {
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
                                            String.valueOf(cl.getOrDefault("fullName", cl.getSubject())),
                                            roles == null ? List.of() : roles, h), null, auths));
                        } catch (Exception ignored) { SecurityContextHolder.clearContext(); }
                    }
                    chain.doFilter(req, res);
                }
            };
            http.csrf(AbstractHttpConfigurer::disable)
                    .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/api/certificates/verify/**", "/actuator/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                            .anyRequest().authenticated())
                    .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class);
            return http.build();
        }
    }
}
