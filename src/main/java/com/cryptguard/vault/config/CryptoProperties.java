package com.cryptguard.vault.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.crypto")
public record CryptoProperties(
        @NotBlank String algorithm,
        @Min(12) int ivLengthBytes,
        @Min(128) int tagLengthBits,
        @NotBlank String kdfAlgorithm,
        @Min(100_000) int kdfIterations,
        @Min(16) int saltLengthBytes
) {
}
