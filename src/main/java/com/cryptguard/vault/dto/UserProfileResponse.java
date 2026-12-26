package com.cryptguard.vault.dto;

import com.cryptguard.vault.entity.AccountStatus;
import com.cryptguard.vault.entity.UserRole;

import java.time.Instant;

public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        UserRole role,
        AccountStatus accountStatus,
        Instant createdAt,
        Instant updatedAt
) {
}
