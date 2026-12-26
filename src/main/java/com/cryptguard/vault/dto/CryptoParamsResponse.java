package com.cryptguard.vault.dto;

public record CryptoParamsResponse(
        String cipherAlgorithm,
        int keyLengthBits,
        int ivLengthBytes,
        int tagLengthBits,
        String kdfAlgorithm,
        int kdfIterations,
        int saltLengthBytes
) {
}
