package com.irislearn.user.repository;

import com.irislearn.user.entity.UserProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUserId(Long userId);
    Page<UserProfile> findByRole(String role, Pageable pageable);
    long countByRole(String role);
    long countByActiveTrue();
}
