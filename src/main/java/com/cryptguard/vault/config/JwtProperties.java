package com.cryptguard.vault.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(
        @NotBlank(message = "JWT secret must be configured via JWT_SECRET")
        String secret,

        @NotBlank
        String issuer,

        @Min(60_000)
        long accessTokenExpirationMs,

        @Min(60_000)
        long refreshTokenExpirationMs
) {
    @Override
    public String toString() {
        return "JwtProperties[secret=REDACTED, issuer=" + issuer
                + ", accessTokenExpirationMs=" + accessTokenExpirationMs
                + ", refreshTokenExpirationMs=" + refreshTokenExpirationMs + "]";
    }
}
