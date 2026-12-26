package com.cryptguard.vault.dto;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long expiresInSeconds,
        String refreshToken,
        UserProfileResponse user
) {
    @Override
    public String toString() {
        return "AuthResponse[tokenType=" + tokenType
                + ", accessToken=REDACTED"
                + ", expiresInSeconds=" + expiresInSeconds
                + ", refreshToken=REDACTED"
                + ", user=" + (user != null ? user.email() : "null") + "]";
    }
}
