package com.irislearn.auth.controller;

import com.irislearn.auth.dto.AuthDtos.*;
import com.irislearn.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Registration, Login, Token Rotation, Logout, and Admin Account Controls")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register/student")
    @Operation(summary = "Register a new student account")
    public ResponseEntity<AuthResponse> registerStudent(@Valid @RequestBody RegisterStudentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerStudent(req));
    }

    @PostMapping("/register/instructor")
    @Operation(summary = "Register a new instructor account (controlled code)")
    public ResponseEntity<AuthResponse> registerInstructor(@Valid @RequestBody RegisterInstructorRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerInstructor(req));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate and receive JWT + refresh token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token and issue a new JWT")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest req) {
        return ResponseEntity.ok(authService.refresh(req));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke current access token and refresh token")
    public ResponseEntity<MessageResponse> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
            @RequestBody(required = false) LogoutRequest req) {
        authService.logout(authHeader, req);
        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        return ResponseEntity.ok(authService.forgotPassword(req));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        return ResponseEntity.ok(authService.resetPassword(req));
    }

    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validate(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
        return ResponseEntity.ok(authService.validateToken(authHeader));
    }

    @GetMapping("/admin/accounts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserSummary>> listAccounts() {
        return ResponseEntity.ok(authService.listAllAccounts());
    }

    @PatchMapping("/admin/accounts/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserSummary> updateStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest req) {
        return ResponseEntity.ok(authService.updateAccountStatus(id, req.active()));
    }
}
