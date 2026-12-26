package com.cryptguard.vault.security;

import com.cryptguard.vault.config.JwtProperties;
import com.cryptguard.vault.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {

    private static final String CLAIM_USER_ID = "uid";
    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_SESSION_ID = "sid";

    private final SecretKey signingKey;
    private final String issuer;
    private final long accessTokenExpirationMs;

    public JwtService(JwtProperties jwtProperties) {
        String rawSecret = jwtProperties.secret();
        if (rawSecret == null || rawSecret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET is missing or blank; set a Base64-encoded key of at least 256 bits (32 bytes)");
        }
        String trimmedSecret = rawSecret.trim();
        if (trimmedSecret.startsWith("${") && trimmedSecret.endsWith("}")) {
            throw new IllegalStateException("JWT_SECRET environment variable is not resolved (placeholder was not replaced)");
        }
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(trimmedSecret);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("JWT_SECRET must be a valid Base64-encoded string", ex);
        }
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET must decode to at least 256 bits (32 bytes)");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.issuer = jwtProperties.issuer();
        this.accessTokenExpirationMs = jwtProperties.accessTokenExpirationMs();
    }

    public String generateAccessToken(User user, String sessionIdentifier) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(accessTokenExpirationMs);

        return Jwts.builder()
                .issuer(issuer)
                .subject(user.getEmail())
                .claim(CLAIM_USER_ID, user.getId())
                .claim(CLAIM_ROLE, user.getRole().name())
                .claim(CLAIM_SESSION_ID, sessionIdentifier)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpirationMs / 1000L;
    }

    public Claims parseAndValidateToken(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractEmail(Claims claims) {
        return claims.getSubject();
    }

    public Long extractUserId(Claims claims) {
        Number uid = claims.get(CLAIM_USER_ID, Number.class);
        return uid != null ? uid.longValue() : null;
    }

    public String extractSessionId(Claims claims) {
        return claims.get(CLAIM_SESSION_ID, String.class);
    }
}
