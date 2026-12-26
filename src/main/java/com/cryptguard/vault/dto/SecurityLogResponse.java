package com.cryptguard.vault.dto;

import com.cryptguard.vault.entity.SecurityEventType;

import java.time.Instant;

public record SecurityLogResponse(
        Long id,
        Long userId,
        SecurityEventType eventType,
        String eventDescription,
        Instant createdAt
) {
}
