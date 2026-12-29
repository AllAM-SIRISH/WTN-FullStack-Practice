package com.irislearn.auth;

import com.irislearn.auth.dto.AuthDtos.LoginRequest;
import com.irislearn.auth.dto.AuthDtos.RegisterInstructorRequest;
import com.irislearn.auth.dto.AuthDtos.RegisterStudentRequest;
import com.irislearn.auth.entity.AuthUser;
import com.irislearn.auth.entity.RefreshToken;
import com.irislearn.auth.repository.AuthUserRepository;
import com.irislearn.auth.repository.PasswordResetTokenRepository;
import com.irislearn.auth.repository.RefreshTokenRepository;
import com.irislearn.auth.repository.RevokedAccessTokenRepository;
import com.irislearn.auth.security.JwtService;
import com.irislearn.auth.service.AuthService;
import com.irislearn.auth.service.OutboxPublisherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock AuthUserRepository userRepo;
    @Mock RefreshTokenRepository refreshRepo;
    @Mock RevokedAccessTokenRepository revokedRepo;
    @Mock PasswordResetTokenRepository resetRepo;
    @Mock OutboxPublisherService outboxService;

    private AuthService authService;
    private BCryptPasswordEncoder encoder;

    @BeforeEach
    void setUp() {
        encoder = new BCryptPasswordEncoder(4);
        JwtService jwtService = new JwtService(
                "unit-test-secret-key-must-be-at-least-64-bytes-long-for-hs256-validation-2026",
                3600000, 604800000);
        authService = new AuthService(userRepo, refreshRepo, revokedRepo, resetRepo,
                encoder, jwtService, outboxService, "IRIS-CODE", "iris.user.events");
    }

    @Test
    void registerStudentHashesPasswordAndPublishesEvent() {
        when(userRepo.existsByEmailIgnoreCase("alice@test.com")).thenReturn(false);
        when(userRepo.save(any(AuthUser.class))).thenAnswer(inv -> {
            AuthUser u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });
        when(refreshRepo.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        var res = authService.registerStudent(new RegisterStudentRequest("Alice", "alice@test.com", "Strong@123"));

        assertNotNull(res.accessToken());
        assertNotNull(res.refreshToken());
        assertEquals(Set.of("ROLE_STUDENT"), res.user().roles());
        verify(outboxService).enqueue(eq("iris.user.events"), eq("USER_REGISTERED"), eq("10"), any());
    }

    @Test
    void registerInstructorRejectsInvalidCode() {
        assertThrows(SecurityException.class, () ->
                authService.registerInstructor(new RegisterInstructorRequest(
                        "Bob", "bob@test.com", "Strong@123", "WRONG", "Java", "Uni")));
    }

    @Test
    void loginRejectsWrongPassword() {
        AuthUser u = new AuthUser();
        u.setId(1L);
        u.setEmail("alice@test.com");
        u.setPasswordHash(encoder.encode("Correct@123"));
        u.setRoles(Set.of("ROLE_STUDENT"));
        when(userRepo.findByEmailIgnoreCase("alice@test.com")).thenReturn(Optional.of(u));

        assertThrows(BadCredentialsException.class, () ->
                authService.login(new LoginRequest("alice@test.com", "Wrong@123")));
    }
}
