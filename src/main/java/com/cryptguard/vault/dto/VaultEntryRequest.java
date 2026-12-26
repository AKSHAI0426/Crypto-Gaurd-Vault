package com.cryptguard.vault.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VaultEntryRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @Size(max = 512, message = "Website URL must not exceed 512 characters")
        @Pattern(
                regexp = "^(https?://.+)?$",
                message = "Website URL must start with http:// or https://"
        )
        String websiteUrl,

        @NotBlank(message = "Username is required")
        @Size(max = 255, message = "Username must not exceed 255 characters")
        String username,

        @NotBlank(message = "Encrypted password ciphertext is required")
        @Size(max = 16384, message = "Encrypted password payload is too large")
        String encryptedPassword,

        @NotBlank(message = "Encryption IV is required")
        @Size(max = 64, message = "Encryption IV must not exceed 64 characters")
        String encryptionIv,

        @Size(max = 100, message = "Category must not exceed 100 characters")
        String category,

        @Size(max = 16384, message = "Notes must not exceed 16384 characters")
        String notes
) {
    @Override
    public String toString() {
        return "VaultEntryRequest[title=" + title
                + ", websiteUrl=" + websiteUrl
                + ", username=" + username
                + ", encryptedPassword=REDACTED"
                + ", encryptionIv=REDACTED"
                + ", category=" + category
                + ", notes=REDACTED]";
    }
}
