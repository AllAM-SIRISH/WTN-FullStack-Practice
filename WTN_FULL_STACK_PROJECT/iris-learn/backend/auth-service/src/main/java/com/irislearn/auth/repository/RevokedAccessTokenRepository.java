package com.irislearn.auth.repository;

import com.irislearn.auth.entity.RevokedAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevokedAccessTokenRepository extends JpaRepository<RevokedAccessToken, Long> {
    boolean existsByJti(String jti);
}
