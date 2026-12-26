package com.cryptguard.vault.dto;

import java.time.Instant;

public record VaultEntryResponse(
        Long id,
        String title,
        String websiteUrl,
        String username,
        String encryptedPassword,
        String encryptionIv,
        String category,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
    @Override
    public String toString() {
        return "VaultEntryResponse[id=" + id
                + ", title=" + title
                + ", category=" + category
                + ", encryptedPassword=REDACTED"
                + ", encryptionIv=REDACTED"
                + ", notes=REDACTED]";
    }
}
