package com.cryptguard.vault.service;

import com.cryptguard.vault.entity.User;
import com.cryptguard.vault.entity.UserSession;
import com.cryptguard.vault.repository.UserSessionRepository;
import com.cryptguard.vault.util.CryptoUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
public class SessionService {

    private static final Duration ACTIVITY_UPDATE_INTERVAL = Duration.ofSeconds(60);

    private final UserSessionRepository sessionRepository;
    private final long sessionTimeoutMs;

    public SessionService(
            UserSessionRepository sessionRepository,
            @Value("${app.security.session.timeout-ms}") long sessionTimeoutMs
    ) {
        this.sessionRepository = sessionRepository;
        this.sessionTimeoutMs = sessionTimeoutMs;
    }

    @Transactional
    public UserSession createSession(User user) {
        Instant now = Instant.now();
        String sessionId = CryptoUtil.generateSecureToken(32);
        UserSession session = new UserSession(
                user,
                sessionId,
                now,
                now.plusMillis(sessionTimeoutMs)
        );
        return sessionRepository.save(session);
    }

    @Transactional
    public boolean validateAndTouchSession(String sessionIdentifier, Long userId) {
        Optional<UserSession> found = sessionRepository.findBySessionIdentifier(sessionIdentifier);
        if (found.isEmpty()) {
            return false;
        }
        UserSession session = found.get();
        Instant now = Instant.now();
        if (!session.getUser().getId().equals(userId) || session.isExpired(now)) {
            return false;
        }
        if (Duration.between(session.getLastActiveAt(), now).compareTo(ACTIVITY_UPDATE_INTERVAL) >= 0) {
            session.setLastActiveAt(now);
            sessionRepository.save(session);
        }
        return true;
    }

    @Transactional
    public UserSession refreshSessionOrCreate(User user) {
        return createSession(user);
    }

    @Transactional
    public void terminateSession(String sessionIdentifier, Long userId) {
        if (sessionIdentifier != null && !sessionIdentifier.isBlank() && userId != null) {
            sessionRepository.deleteBySessionIdentifierAndUserId(sessionIdentifier, userId);
        }
    }
}
