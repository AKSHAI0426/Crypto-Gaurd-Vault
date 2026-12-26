package com.cryptguard.vault.security;

import com.cryptguard.vault.config.JwtProperties;
import com.cryptguard.vault.entity.AccountStatus;
import com.cryptguard.vault.entity.User;
import com.cryptguard.vault.entity.UserRole;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.SecureRandom;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String ISSUER = "cryptguard-vault";
    private static final long ACCESS_MS = 900_000L;
    private static final long REFRESH_MS = 604_800_000L;

    private static String generateBase64Secret(int byteLength) {
        byte[] bytes = new byte[byteLength];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static User sampleUser() {
        User user = new User("Alice Example", "alice@example.com", "hashed", UserRole.ROLE_USER, AccountStatus.ACTIVE);
        ReflectionTestUtils.setField(user, "id", 42L);
        return user;
    }

    @Test
    void validStrongBase64SecretGeneratesAndValidatesToken() {
        String secret = generateBase64Secret(48); // 384 bits (>= 256 bits required for HS256)
        JwtService jwtService = new JwtService(new JwtProperties(secret, ISSUER, ACCESS_MS, REFRESH_MS));

        User user = sampleUser();
        String token = jwtService.generateAccessToken(user, "session-abc");
        Claims claims = jwtService.parseAndValidateToken(token);

        assertThat(claims.getIssuer()).isEqualTo(ISSUER);
        assertThat(jwtService.extractEmail(claims)).isEqualTo("alice@example.com");
        assertThat(jwtService.extractUserId(claims)).isEqualTo(42L);
        assertThat(jwtService.extractSessionId(claims)).isEqualTo("session-abc");
        assertThat(claims.get("role", String.class)).isEqualTo("ROLE_USER");
        assertThat(jwtService.getAccessTokenExpirationSeconds()).isEqualTo(900L);
    }

    @Test
    void secretWithSurroundingWhitespaceIsTrimmedAndAccepted() {
        String secret = "  " + generateBase64Secret(32) + "\r\n";
        JwtService jwtService = new JwtService(new JwtProperties(secret, ISSUER, ACCESS_MS, REFRESH_MS));

        String token = jwtService.generateAccessToken(sampleUser(), "session-trim");
        assertThat(jwtService.parseAndValidateToken(token).getSubject()).isEqualTo("alice@example.com");
    }

    @Test
    void unresolvedPlaceholderThrowsClearIllegalStateException() {
        JwtProperties props = new JwtProperties("${JWT_SECRET}", ISSUER, ACCESS_MS, REFRESH_MS);

        assertThatThrownBy(() -> new JwtService(props))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("placeholder");
    }

    @Test
    void invalidBase64ContainingDollarSignThrowsIllegalStateException() {
        JwtProperties props = new JwtProperties("not$valid$base64$secret", ISSUER, ACCESS_MS, REFRESH_MS);

        assertThatThrownBy(() -> new JwtService(props))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("valid Base64-encoded string")
                .hasCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void keyShorterThan256BitsIsRejected() {
        String shortSecret = generateBase64Secret(16); // 128 bits
        JwtProperties props = new JwtProperties(shortSecret, ISSUER, ACCESS_MS, REFRESH_MS);

        assertThatThrownBy(() -> new JwtService(props))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("256 bits");
    }

    @Test
    void blankSecretIsRejected() {
        JwtProperties props = new JwtProperties("   ", ISSUER, ACCESS_MS, REFRESH_MS);

        assertThatThrownBy(() -> new JwtService(props))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("missing or blank");
    }

    @Test
    void missingEnvVarWithEmptyDefaultFailsJwtPropertiesValidation() {
        new ApplicationContextRunner()
                .withUserConfiguration(JwtPropertiesTestConfig.class)
                .withPropertyValues(
                        "app.security.jwt.secret=${JWT_SECRET:}",
                        "app.security.jwt.issuer=cryptguard-vault",
                        "app.security.jwt.access-token-expiration-ms=900000",
                        "app.security.jwt.refresh-token-expiration-ms=604800000"
                )
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("JWT secret must be configured via JWT_SECRET");
                });
    }

    @Configuration
    @EnableConfigurationProperties(JwtProperties.class)
    static class JwtPropertiesTestConfig {
    }
}
