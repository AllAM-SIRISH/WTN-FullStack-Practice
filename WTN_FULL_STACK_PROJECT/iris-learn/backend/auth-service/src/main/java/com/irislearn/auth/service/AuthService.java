package com.irislearn.auth.service;

import com.irislearn.auth.dto.AuthDtos.*;
import com.irislearn.auth.entity.AuthUser;
import com.irislearn.auth.entity.PasswordResetToken;
import com.irislearn.auth.entity.RefreshToken;
import com.irislearn.auth.entity.RevokedAccessToken;
import com.irislearn.auth.repository.AuthUserRepository;
import com.irislearn.auth.repository.PasswordResetTokenRepository;
import com.irislearn.auth.repository.RefreshTokenRepository;
import com.irislearn.auth.repository.RevokedAccessTokenRepository;
import com.irislearn.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class AuthService {

    private final AuthUserRepository userRepo;
    private final RefreshTokenRepository refreshRepo;
    private final RevokedAccessTokenRepository revokedRepo;
    private final PasswordResetTokenRepository resetRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OutboxPublisherService outboxService;
    private final String instructorCode;
    private final String userEventsTopic;

    public AuthService(AuthUserRepository userRepo,
                       RefreshTokenRepository refreshRepo,
                       RevokedAccessTokenRepository revokedRepo,
                       PasswordResetTokenRepository resetRepo,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       OutboxPublisherService outboxService,
                       @Value("${security.instructor-registration-code:}") String instructorCode,
                       @Value("${iris.kafka.topics.user-events:iris.user.events}") String userEventsTopic) {
        this.userRepo = userRepo;
        this.refreshRepo = refreshRepo;
        this.revokedRepo = revokedRepo;
        this.resetRepo = resetRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.outboxService = outboxService;
        this.instructorCode = instructorCode;
        this.userEventsTopic = userEventsTopic;
    }

    @Transactional
    public AuthResponse registerStudent(RegisterStudentRequest req) {
        if (userRepo.existsByEmailIgnoreCase(req.email())) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        AuthUser user = new AuthUser();
        user.setFullName(req.fullName().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRoles(Set.of("ROLE_STUDENT"));
        user = userRepo.save(user);

        outboxService.enqueue(userEventsTopic, "USER_REGISTERED", String.valueOf(user.getId()), Map.of(
                "userId", user.getId(),
                "email", user.getEmail(),
                "fullName", user.getFullName(),
                "role", "ROLE_STUDENT"
        ));
        return issueTokenPair(user, UUID.randomUUID().toString());
    }

    @Transactional
    public AuthResponse registerInstructor(RegisterInstructorRequest req) {
        if (instructorCode != null && !instructorCode.isBlank()) {
            if (req.instructorCode() == null || !instructorCode.equals(req.instructorCode().trim())) {
                throw new SecurityException("Invalid instructor registration code");
            }
        }
        if (userRepo.existsByEmailIgnoreCase(req.email())) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        AuthUser user = new AuthUser();
        user.setFullName(req.fullName().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRoles(Set.of("ROLE_INSTRUCTOR"));
        user = userRepo.save(user);

        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", user.getId());
        payload.put("email", user.getEmail());
        payload.put("fullName", user.getFullName());
        payload.put("role", "ROLE_INSTRUCTOR");
        payload.put("headline", req.headline() == null ? "" : req.headline());
        payload.put("organization", req.organization() == null ? "" : req.organization());
        outboxService.enqueue(userEventsTopic, "INSTRUCTOR_REGISTERED", String.valueOf(user.getId()), payload);

        return issueTokenPair(user, UUID.randomUUID().toString());
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        AuthUser user = userRepo.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!user.isActive()) {
            throw new SecurityException("Your account has been deactivated. Contact an administrator.");
        }
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        return issueTokenPair(user, UUID.randomUUID().toString());
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest req) {
        String hash = jwtService.sha256(req.refreshToken());
        RefreshToken existing = refreshRepo.findByTokenHash(hash)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

        if (existing.isRevoked()) {
            refreshRepo.revokeFamily(existing.getFamilyId());
            throw new SecurityException("Refresh token reuse detected. Please log in again.");
        }
        if (existing.getExpiresAt().isBefore(Instant.now())) {
            existing.setRevoked(true);
            refreshRepo.save(existing);
            throw new BadCredentialsException("Refresh token expired");
        }

        AuthUser user = userRepo.findById(existing.getUserId())
                .orElseThrow(() -> new BadCredentialsException("User not found"));
        if (!user.isActive()) {
            throw new SecurityException("Account deactivated");
        }
        existing.setRevoked(true);
        refreshRepo.save(existing);
        return issueTokenPair(user, existing.getFamilyId());
    }

    @Transactional
    public void logout(String bearerHeader, LogoutRequest req) {
        if (bearerHeader != null && bearerHeader.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.parseClaims(bearerHeader.substring(7));
                if (claims.getId() != null && !revokedRepo.existsByJti(claims.getId())) {
                    RevokedAccessToken rev = new RevokedAccessToken();
                    rev.setJti(claims.getId());
                    rev.setExpiresAt(claims.getExpiration().toInstant());
                    revokedRepo.save(rev);
                }
            } catch (Exception ignored) {
            }
        }
        if (req != null && req.refreshToken() != null && !req.refreshToken().isBlank()) {
            refreshRepo.findByTokenHash(jwtService.sha256(req.refreshToken()))
                    .ifPresent(rt -> {
                        rt.setRevoked(true);
                        refreshRepo.save(rt);
                    });
        }
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest req) {
        Optional<AuthUser> opt = userRepo.findByEmailIgnoreCase(req.email().trim());
        if (opt.isEmpty()) {
            return new MessageResponse("If an account exists for that email, a reset token has been generated.");
        }
        String rawToken = jwtService.generateOpaqueToken();
        PasswordResetToken reset = new PasswordResetToken();
        reset.setUserId(opt.get().getId());
        reset.setTokenHash(jwtService.sha256(rawToken));
        reset.setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));
        resetRepo.save(reset);
        return new MessageResponse(
                "Password reset token generated (local demo flow). Use it on the reset screen within 30 minutes.",
                rawToken
        );
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest req) {
        PasswordResetToken reset = resetRepo.findByTokenHash(jwtService.sha256(req.token()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid password reset token"));
        if (reset.isUsed() || reset.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Reset token is expired or already used");
        }
        AuthUser user = userRepo.findById(reset.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepo.save(user);
        reset.setUsed(true);
        resetRepo.save(reset);
        refreshRepo.revokeAllForUser(user.getId());
        return new MessageResponse("Password reset successfully. Please sign in with your new password.");
    }

    public Map<String, Object> validateToken(String bearerHeader) {
        if (bearerHeader == null || !bearerHeader.startsWith("Bearer ")) {
            return Map.of("valid", false);
        }
        try {
            Claims claims = jwtService.parseClaims(bearerHeader.substring(7));
            boolean revoked = claims.getId() != null && revokedRepo.existsByJti(claims.getId());
            if (revoked) {
                return Map.of("valid", false, "reason", "Token revoked");
            }
            return Map.of(
                    "valid", true,
                    "userId", claims.get("userId"),
                    "email", claims.getSubject(),
                    "fullName", claims.getOrDefault("fullName", ""),
                    "roles", claims.get("roles")
            );
        } catch (Exception e) {
            return Map.of("valid", false, "reason", e.getMessage());
        }
    }

    public List<UserSummary> listAllAccounts() {
        return userRepo.findAll().stream()
                .map(u -> new UserSummary(u.getId(), u.getEmail(), u.getFullName(), u.getRoles(), u.isActive()))
                .toList();
    }

    @Transactional
    public UserSummary updateAccountStatus(Long userId, boolean active) {
        AuthUser user = userRepo.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User account not found"));
        user.setActive(active);
        user = userRepo.save(user);
        if (!active) {
            refreshRepo.revokeAllForUser(userId);
        }
        return new UserSummary(user.getId(), user.getEmail(), user.getFullName(), user.getRoles(), user.isActive());
    }

    private AuthResponse issueTokenPair(AuthUser user, String familyId) {
        String accessToken = jwtService.generateAccessToken(user);
        String rawRefresh = jwtService.generateOpaqueToken();
        RefreshToken rt = new RefreshToken();
        rt.setUserId(user.getId());
        rt.setFamilyId(familyId);
        rt.setTokenHash(jwtService.sha256(rawRefresh));
        rt.setExpiresAt(jwtService.getRefreshExpiry());
        refreshRepo.save(rt);

        return new AuthResponse(
                accessToken,
                rawRefresh,
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                new UserSummary(user.getId(), user.getEmail(), user.getFullName(), user.getRoles(), user.isActive())
        );
    }
}
