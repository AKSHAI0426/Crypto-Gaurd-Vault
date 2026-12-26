package com.cryptguard.vault.service;

import com.cryptguard.vault.dto.PagedResponse;
import com.cryptguard.vault.dto.SecurityLogResponse;
import com.cryptguard.vault.entity.SecurityEventType;
import com.cryptguard.vault.entity.SecurityLog;
import com.cryptguard.vault.entity.User;
import com.cryptguard.vault.repository.SecurityLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SecurityLogService {

    private static final Logger log = LoggerFactory.getLogger(SecurityLogService.class);
    private static final int MAX_DESCRIPTION_LENGTH = 500;

    private final SecurityLogRepository securityLogRepository;

    public SecurityLogService(SecurityLogRepository securityLogRepository) {
        this.securityLogRepository = securityLogRepository;
    }

    /**
     * Persists a security audit event within the caller's transaction context.
     * Changed from REQUIRES_NEW to REQUIRED to avoid deadlocks when logging
     * events for newly created entities that haven't been committed yet.
     */
    @Transactional
    public void recordEvent(User user, SecurityEventType eventType, String description) {
        String safeDescription = truncate(description);
        SecurityLog entry = new SecurityLog(user, eventType, safeDescription);
        securityLogRepository.save(entry);
        log.info("Audit event={} userId={} detail={}",
                eventType,
                user != null ? user.getId() : "anonymous",
                safeDescription);
    }

    @Transactional(readOnly = true)
    public PagedResponse<SecurityLogResponse> getLogsForUser(Long userId, Pageable pageable) {
        Page<SecurityLogResponse> page = securityLogRepository
                .findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<SecurityLogResponse> getAllLogs(SecurityEventType eventType, Pageable pageable) {
        Page<SecurityLog> page = (eventType != null)
                ? securityLogRepository.findByEventTypeOrderByCreatedAtDesc(eventType, pageable)
                : securityLogRepository.findAllByOrderByCreatedAtDesc(pageable);
        return PagedResponse.from(page.map(this::toResponse));
    }

    private SecurityLogResponse toResponse(SecurityLog entry) {
        return new SecurityLogResponse(
                entry.getId(),
                entry.getUser() != null ? entry.getUser().getId() : null,
                entry.getEventType(),
                entry.getEventDescription(),
                entry.getCreatedAt()
        );
    }

    private String truncate(String text) {
        if (text == null || text.isBlank()) {
            return "No additional detail";
        }
        return text.length() <= MAX_DESCRIPTION_LENGTH
                ? text
                : text.substring(0, MAX_DESCRIPTION_LENGTH);
    }
}
