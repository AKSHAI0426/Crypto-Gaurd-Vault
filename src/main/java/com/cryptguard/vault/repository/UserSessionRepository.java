package com.cryptguard.vault.repository;

import com.cryptguard.vault.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    Optional<UserSession> findBySessionIdentifier(String sessionIdentifier);

    @Modifying
    @Query("DELETE FROM UserSession s WHERE s.sessionIdentifier = :sessionIdentifier AND s.user.id = :userId")
    int deleteBySessionIdentifierAndUserId(
            @Param("sessionIdentifier") String sessionIdentifier,
            @Param("userId") Long userId
    );

    @Modifying
    @Query("DELETE FROM UserSession s WHERE s.expiresAt < :cutoff")
    int deleteExpiredSessions(@Param("cutoff") Instant cutoff);
}
