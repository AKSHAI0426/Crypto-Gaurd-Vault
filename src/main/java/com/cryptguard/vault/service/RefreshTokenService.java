package com.cryptguard.vault.service;

import com.cryptguard.vault.config.JwtProperties;
import com.cryptguard.vault.entity.RefreshToken;
import com.cryptguard.vault.entity.User;
import com.cryptguard.vault.exception.InvalidTokenException;
import com.cryptguard.vault.repository.RefreshTokenRepository;
import com.cryptguard.vault.util.CryptoUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshTokenExpirationMs;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, JwtProperties jwtProperties) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenExpirationMs = jwtProperties.refreshTokenExpirationMs();
    }

    @Transactional
    public String issueToken(User user) {
        String rawToken = CryptoUtil.generateSecureToken(48);
        String tokenHash = CryptoUtil.sha256Hex(rawToken);
        Instant expiry = Instant.now().plusMillis(refreshTokenExpirationMs);
        refreshTokenRepository.save(new RefreshToken(user, tokenHash, expiry));
        return rawToken;
    }

    /**
     * Validates the provided refresh token, revokes it (single-use rotation),
     * and returns the owning user together with a newly issued raw refresh token.
     */
    @Transactional
    public RotatedRefreshToken rotateToken(String rawRefreshToken) {
        String tokenHash = CryptoUtil.sha256Hex(rawRefreshToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidTokenException("Refresh token is invalid"));

        if (existing.isRevoked() || existing.isExpired(Instant.now())) {
            throw new InvalidTokenException("Refresh token is expired or revoked");
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        User owner = existing.getUser();
        String replacement = issueToken(owner);
        return new RotatedRefreshToken(owner, replacement);
    }

    @Transactional
    public void revokeTokenForUser(String rawRefreshToken, Long userId) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            refreshTokenRepository.revokeAllActiveByUserId(userId);
            return;
        }
        String tokenHash = CryptoUtil.sha256Hex(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            if (token.getUser().getId().equals(userId) && !token.isRevoked()) {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            }
        });
    }

    public record RotatedRefreshToken(User user, String newRawRefreshToken) {
        @Override
        public String toString() {
            return "RotatedRefreshToken[userId=" + user.getId() + ", newRawRefreshToken=REDACTED]";
        }
    }
}
