package com.cryptguard.vault.dto;

import jakarta.validation.constraints.Size;

public record LogoutRequest(
        @Size(max = 512, message = "Refresh token format is invalid")
        String refreshToken
) {
    @Override
    public String toString() {
        return "LogoutRequest[refreshToken=REDACTED]";
    }
}
