package com.irislearn.user.controller;

import com.irislearn.user.entity.UserProfile;
import com.irislearn.user.repository.UserProfileRepository;
import com.irislearn.user.security.SecurityConfig.CurrentUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User Profiles and Administration")
public class UserController {

    private static final Set<String> ALLOWED_IMG_EXT = Set.of("png", "jpg", "jpeg", "webp");

    private final UserProfileRepository profileRepo;
    private final Path storageDir;

    public UserController(UserProfileRepository profileRepo,
                          @Value("${iris.storage.profiles-dir:./storage/profiles}") String profilesDir) {
        this.profileRepo = profileRepo;
        this.storageDir = Path.of(profilesDir).toAbsolutePath().normalize();
    }

    public record ProfileDto(Long userId, String email, String fullName, String role,
                             String bio, String headline, String phone, String organization,
                             String profileImagePath, boolean active) {
        static ProfileDto from(UserProfile p) {
            return new ProfileDto(p.getUserId(), p.getEmail(), p.getFullName(), p.getRole(),
                    p.getBio(), p.getHeadline(), p.getPhone(), p.getOrganization(),
                    p.getProfileImagePath(), p.isActive());
        }
    }

    public record UpdateProfileRequest(
            @Size(min = 2, max = 150) String fullName,
            @Size(max = 1000) String bio,
            @Size(max = 200) String headline,
            @Size(max = 30) String phone,
            @Size(max = 150) String organization
    ) {}

    public record StatusRequest(boolean active) {}
    public record RoleRequest(String role) {}

    @GetMapping("/me")
    public ResponseEntity<ProfileDto> me(@AuthenticationPrincipal CurrentUser user) {
        return ResponseEntity.ok(ProfileDto.from(getOrProvision(user)));
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileDto> updateMe(@AuthenticationPrincipal CurrentUser user,
                                               @Valid @RequestBody UpdateProfileRequest req) {
        UserProfile p = getOrProvision(user);
        if (req.fullName() != null && !req.fullName().isBlank()) p.setFullName(req.fullName().trim());
        if (req.bio() != null) p.setBio(req.bio().trim());
        if (req.headline() != null) p.setHeadline(req.headline().trim());
        if (req.phone() != null) p.setPhone(req.phone().trim());
        if (req.organization() != null) p.setOrganization(req.organization().trim());
        return ResponseEntity.ok(ProfileDto.from(profileRepo.save(p)));
    }

    @PostMapping("/me/avatar")
    public ResponseEntity<ProfileDto> uploadAvatar(@AuthenticationPrincipal CurrentUser user,
                                                   @RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getOriginalFilename() == null) {
            return ResponseEntity.badRequest().build();
        }
        String original = Path.of(file.getOriginalFilename()).getFileName().toString();
        int dot = original.lastIndexOf('.');
        String ext = dot >= 0 ? original.substring(dot + 1).toLowerCase() : "";
        if (!ALLOWED_IMG_EXT.contains(ext)) {
            return ResponseEntity.badRequest().build();
        }
        Files.createDirectories(storageDir);
        String stored = "avatar-" + user.userId() + "-" + UUID.randomUUID() + "." + ext;
        Path target = storageDir.resolve(stored).normalize();
        if (!target.startsWith(storageDir)) {
            return ResponseEntity.badRequest().build();
        }
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        UserProfile p = getOrProvision(user);
        p.setProfileImagePath("/api/users/avatar/" + stored);
        return ResponseEntity.ok(ProfileDto.from(profileRepo.save(p)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<ProfileDto>> listUsers(
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<UserProfile> result = (role != null && !role.isBlank())
                ? profileRepo.findByRole(role, pageable)
                : profileRepo.findAll(pageable);
        return ResponseEntity.ok(result.map(ProfileDto::from));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ProfileDto> getByUserId(@AuthenticationPrincipal CurrentUser current,
                                                  @PathVariable Long userId) {
        if (!current.hasRole("ROLE_ADMIN") && !current.userId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        return profileRepo.findByUserId(userId)
                .map(p -> ResponseEntity.ok(ProfileDto.from(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProfileDto> setStatus(@PathVariable Long userId, @RequestBody StatusRequest req) {
        UserProfile p = profileRepo.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("Profile not found"));
        p.setActive(req.active());
        return ResponseEntity.ok(ProfileDto.from(profileRepo.save(p)));
    }

    @PatchMapping("/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProfileDto> setRole(@PathVariable Long userId, @RequestBody RoleRequest req) {
        if (!Set.of("ROLE_STUDENT", "ROLE_INSTRUCTOR", "ROLE_ADMIN").contains(req.role())) {
            return ResponseEntity.badRequest().build();
        }
        UserProfile p = profileRepo.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("Profile not found"));
        p.setRole(req.role());
        return ResponseEntity.ok(ProfileDto.from(profileRepo.save(p)));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> stats() {
        return ResponseEntity.ok(Map.of(
                "totalUsers", profileRepo.count(),
                "activeUsers", profileRepo.countByActiveTrue(),
                "students", profileRepo.countByRole("ROLE_STUDENT"),
                "instructors", profileRepo.countByRole("ROLE_INSTRUCTOR"),
                "admins", profileRepo.countByRole("ROLE_ADMIN")
        ));
    }

    private UserProfile getOrProvision(CurrentUser user) {
        return profileRepo.findByUserId(user.userId()).orElseGet(() -> {
            UserProfile p = new UserProfile();
            p.setUserId(user.userId());
            p.setEmail(user.email());
            p.setFullName(user.fullName());
            p.setRole(user.primaryRole());
            return profileRepo.save(p);
        });
    }
}
