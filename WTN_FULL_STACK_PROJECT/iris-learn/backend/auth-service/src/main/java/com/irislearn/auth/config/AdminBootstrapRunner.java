package com.irislearn.auth.config;

import com.irislearn.auth.entity.AuthUser;
import com.irislearn.auth.repository.AuthUserRepository;
import com.irislearn.auth.service.OutboxPublisherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;

@Component
public class AdminBootstrapRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final AuthUserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final OutboxPublisherService outboxService;
    private final String adminEmail;
    private final String adminPassword;
    private final String adminFullName;
    private final boolean seedDemoAccounts;
    private final String userEventsTopic;

    public AdminBootstrapRunner(
            AuthUserRepository userRepo,
            PasswordEncoder passwordEncoder,
            OutboxPublisherService outboxService,
            @Value("${iris.bootstrap.admin-email:}") String adminEmail,
            @Value("${iris.bootstrap.admin-password:}") String adminPassword,
            @Value("${iris.bootstrap.admin-full-name:System Administrator}") String adminFullName,
            @Value("${iris.bootstrap.seed-demo-accounts:true}") boolean seedDemoAccounts,
            @Value("${iris.kafka.topics.user-events:iris.user.events}") String userEventsTopic) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.outboxService = outboxService;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminFullName = adminFullName;
        this.seedDemoAccounts = seedDemoAccounts;
        this.userEventsTopic = userEventsTopic;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!adminEmail.isBlank() && !adminPassword.isBlank() && !userRepo.existsByEmailIgnoreCase(adminEmail)) {
            createAccount(adminEmail, adminPassword, adminFullName, "ROLE_ADMIN", "USER_REGISTERED");
            log.info("Bootstrapped initial admin account: {}", adminEmail);
        }
        if (seedDemoAccounts) {
            if (!userRepo.existsByEmailIgnoreCase("instructor@irislearn.local")) {
                createAccount("instructor@irislearn.local", "Instructor@123!", "Dr. Aarav Sharma",
                        "ROLE_INSTRUCTOR", "INSTRUCTOR_REGISTERED");
                log.info("Seeded demo instructor account: instructor@irislearn.local");
            }
            if (!userRepo.existsByEmailIgnoreCase("student@irislearn.local")) {
                createAccount("student@irislearn.local", "Student@123!", "Ananya Verma",
                        "ROLE_STUDENT", "USER_REGISTERED");
                log.info("Seeded demo student account: student@irislearn.local");
            }
        }
    }

    private void createAccount(String email, String rawPassword, String fullName, String role, String eventType) {
        AuthUser u = new AuthUser();
        u.setEmail(email.toLowerCase());
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setFullName(fullName);
        u.setRoles(Set.of(role));
        u = userRepo.save(u);
        outboxService.enqueue(userEventsTopic, eventType, String.valueOf(u.getId()), Map.of(
                "userId", u.getId(),
                "email", u.getEmail(),
                "fullName", u.getFullName(),
                "role", role
        ));
    }
}
