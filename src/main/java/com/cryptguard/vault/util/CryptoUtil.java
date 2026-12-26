package com.cryptguard.vault.util;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Cryptographic utility implementing AES-256-GCM authenticated encryption,
 * PBKDF2-HMAC-SHA256 master-key derivation, secure random IV/token generation,
 * SHA-256 token hashing, and ciphertext/IV format validation.
 *
 * <p>No keys are hardcoded or persisted by this utility. The Vanilla JS frontend
 * uses identical Web Crypto API parameters (AES-GCM 256-bit, 96-bit IV, 128-bit tag,
 * PBKDF2-HMAC-SHA256) so vault entries can be encrypted client-side before upload.
 */
public final class CryptoUtil {

    public static final String AES_ALGORITHM = "AES";
    public static final String AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding";
    public static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
    public static final int AES_KEY_LENGTH_BITS = 256;
    public static final int GCM_IV_LENGTH_BYTES = 12;   // 96-bit recommended nonce for GCM
    public static final int GCM_TAG_LENGTH_BITS = 128;  // 16-byte authentication tag
    public static final int GCM_TAG_LENGTH_BYTES = 16;
    public static final int DEFAULT_SALT_LENGTH_BYTES = 16;
    public static final int DEFAULT_PBKDF2_ITERATIONS = 600_000;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Base64.Encoder BASE64_ENCODER = Base64.getEncoder();
    private static final Base64.Decoder BASE64_DECODER = Base64.getDecoder();
    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private CryptoUtil() {
    }

    /**
     * Generates a unique cryptographically secure random 96-bit (12-byte) IV for AES-GCM.
     */
    public static byte[] generateIv() {
        byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
        SECURE_RANDOM.nextBytes(iv);
        return iv;
    }

    /**
     * Generates a cryptographically secure random salt for key derivation.
     */
    public static byte[] generateSalt(int byteLength) {
        if (byteLength < 16) {
            throw new IllegalArgumentException("Salt length must be at least 16 bytes");
        }
        byte[] salt = new byte[byteLength];
        SECURE_RANDOM.nextBytes(salt);
        return salt;
    }

    /**
     * Generates an opaque URL-safe Base64 token using {@link SecureRandom}.
     */
    public static String generateSecureToken(int byteLength) {
        if (byteLength < 32) {
            throw new IllegalArgumentException("Token entropy must be at least 32 bytes");
        }
        byte[] randomBytes = new byte[byteLength];
        SECURE_RANDOM.nextBytes(randomBytes);
        return BASE64_URL_ENCODER.encodeToString(randomBytes);
    }

    /**
     * Derives a 256-bit AES {@link SecretKey} from a master password and salt using PBKDF2-HMAC-SHA256.
     */
    public static SecretKey deriveKeyPbkdf2(char[] masterPassword, byte[] salt, int iterations)
            throws GeneralSecurityException {
        if (masterPassword == null || masterPassword.length == 0) {
            throw new IllegalArgumentException("Master password must not be empty");
        }
        if (salt == null || salt.length < 16) {
            throw new IllegalArgumentException("Salt must be at least 16 bytes");
        }
        if (iterations < 100_000) {
            throw new IllegalArgumentException("PBKDF2 iterations must be at least 100,000");
        }

        KeySpec spec = new PBEKeySpec(masterPassword, salt, iterations, AES_KEY_LENGTH_BITS);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
        byte[] derivedKeyBytes = factory.generateSecret(spec).getEncoded();
        try {
            return new SecretKeySpec(derivedKeyBytes, AES_ALGORITHM);
        } finally {
            Arrays.fill(derivedKeyBytes, (byte) 0);
        }
    }

    /**
     * Encrypts plaintext using AES-256-GCM with a freshly generated unique 96-bit IV.
     */
    public static EncryptionPayload encryptAesGcm(byte[] plaintext, SecretKey key, byte[] aad)
            throws GeneralSecurityException {
        byte[] iv = generateIv();
        byte[] ciphertext = encryptAesGcm(plaintext, key, iv, aad);
        return new EncryptionPayload(
                BASE64_ENCODER.encodeToString(ciphertext),
                BASE64_ENCODER.encodeToString(iv)
        );
    }

    /**
     * Encrypts plaintext using AES-256-GCM with a caller-supplied unique 96-bit IV.
     * Callers MUST guarantee the IV is never reused with the same key.
     */
    public static byte[] encryptAesGcm(byte[] plaintext, SecretKey key, byte[] iv, byte[] aad)
            throws GeneralSecurityException {
        validateAes256Key(key);
        validateIv(iv);

        Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, gcmSpec);
        if (aad != null && aad.length > 0) {
            cipher.updateAAD(aad);
        }
        return cipher.doFinal(plaintext);
    }

    /**
     * Decrypts AES-256-GCM ciphertext (including appended 128-bit authentication tag).
     */
    public static byte[] decryptAesGcm(byte[] ciphertextWithTag, SecretKey key, byte[] iv, byte[] aad)
            throws GeneralSecurityException {
        validateAes256Key(key);
        validateIv(iv);
        if (ciphertextWithTag == null || ciphertextWithTag.length < GCM_TAG_LENGTH_BYTES) {
            throw new IllegalArgumentException("Ciphertext is too short to contain a GCM authentication tag");
        }

        Cipher cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, gcmSpec);
        if (aad != null && aad.length > 0) {
            cipher.updateAAD(aad);
        }
        return cipher.doFinal(ciphertextWithTag);
    }

    /**
     * Computes a lowercase hexadecimal SHA-256 digest (used for storing refresh token hashes).
     */
    public static String sha256Hex(String value) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Input value must not be empty");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable", ex);
        }
    }

    /**
     * Validates that the supplied string is valid Base64 decoding to exactly 12 bytes (96 bits).
     */
    public static boolean isValidBase64Iv96Bit(String base64Iv) {
        if (base64Iv == null || base64Iv.isBlank()) {
            return false;
        }
        try {
            byte[] decoded = BASE64_DECODER.decode(base64Iv);
            return decoded.length == GCM_IV_LENGTH_BYTES;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * Validates that the supplied string is valid Base64 representing AES-GCM ciphertext
     * with at least a 128-bit (16-byte) authentication tag.
     */
    public static boolean isValidBase64Ciphertext(String base64Ciphertext) {
        if (base64Ciphertext == null || base64Ciphertext.isBlank()) {
            return false;
        }
        try {
            byte[] decoded = BASE64_DECODER.decode(base64Ciphertext);
            return decoded.length >= GCM_TAG_LENGTH_BYTES + 1;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static void validateAes256Key(SecretKey key) {
        if (key == null || key.getEncoded() == null || key.getEncoded().length != 32) {
            throw new IllegalArgumentException("AES-256 key must be exactly 32 bytes (256 bits)");
        }
    }

    private static void validateIv(byte[] iv) {
        if (iv == null || iv.length != GCM_IV_LENGTH_BYTES) {
            throw new IllegalArgumentException("AES-GCM IV must be exactly 12 bytes (96 bits)");
        }
    }

    /**
     * Container for Base64-encoded AES-256-GCM ciphertext (with tag) and 96-bit IV.
     */
    public record EncryptionPayload(String ciphertextBase64, String ivBase64) {
        @Override
        public String toString() {
            return "EncryptionPayload[ciphertext=REDACTED, iv=REDACTED]";
        }
    }
}
