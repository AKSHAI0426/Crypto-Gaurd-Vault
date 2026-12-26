package com.cryptguard.vault.service;

import com.cryptguard.vault.config.CryptoProperties;
import com.cryptguard.vault.dto.CryptoParamsResponse;
import com.cryptguard.vault.dto.PagedResponse;
import com.cryptguard.vault.dto.VaultEntryRequest;
import com.cryptguard.vault.dto.VaultEntryResponse;
import com.cryptguard.vault.dto.VaultEntryUpdateRequest;
import com.cryptguard.vault.entity.SecurityEventType;
import com.cryptguard.vault.entity.User;
import com.cryptguard.vault.entity.VaultEntry;
import com.cryptguard.vault.exception.InvalidCiphertextException;
import com.cryptguard.vault.exception.IvReuseException;
import com.cryptguard.vault.exception.ResourceNotFoundException;
import com.cryptguard.vault.repository.UserRepository;
import com.cryptguard.vault.repository.VaultEntryRepository;
import com.cryptguard.vault.util.CryptoUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VaultService {

    private static final String DEFAULT_CATEGORY = "GENERAL";

    private final VaultEntryRepository vaultEntryRepository;
    private final UserRepository userRepository;
    private final SecurityLogService securityLogService;
    private final CryptoProperties cryptoProperties;

    public VaultService(
            VaultEntryRepository vaultEntryRepository,
            UserRepository userRepository,
            SecurityLogService securityLogService,
            CryptoProperties cryptoProperties
    ) {
        this.vaultEntryRepository = vaultEntryRepository;
        this.userRepository = userRepository;
        this.securityLogService = securityLogService;
        this.cryptoProperties = cryptoProperties;
    }

    public CryptoParamsResponse getCryptoParams() {
        return new CryptoParamsResponse(
                cryptoProperties.algorithm(),
                CryptoUtil.AES_KEY_LENGTH_BITS,
                cryptoProperties.ivLengthBytes(),
                cryptoProperties.tagLengthBits(),
                cryptoProperties.kdfAlgorithm(),
                cryptoProperties.kdfIterations(),
                cryptoProperties.saltLengthBytes()
        );
    }

    @Transactional
    public VaultEntryResponse createEntry(Long userId, VaultEntryRequest request) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null");
        }
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        validateCiphertextAndIv(request.encryptedPassword(), request.encryptionIv());

        String trimmedIv = request.encryptionIv().trim();
        if (vaultEntryRepository.existsByUserIdAndEncryptionIv(userId, trimmedIv)) {
            throw new IvReuseException("Encryption IV has already been used for another vault record");
        }

        VaultEntry entry = new VaultEntry();
        entry.setUser(owner);
        entry.setTitle(request.title().trim());
        entry.setWebsiteUrl(blankToNull(request.websiteUrl()));
        entry.setUsername(request.username().trim());
        entry.setEncryptedPassword(request.encryptedPassword().trim());
        entry.setEncryptionIv(trimmedIv);
        entry.setCategory(normalizeCategory(request.category()));
        entry.setNotes(blankToNull(request.notes()));

        VaultEntry saved = vaultEntryRepository.save(entry);
        securityLogService.recordEvent(
                owner,
                SecurityEventType.VAULT_ENTRY_CREATED,
                "Created vault record id=" + saved.getId() + " category=" + saved.getCategory()
        );
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<VaultEntryResponse> listEntries(
            Long userId,
            String category,
            String search,
            Pageable pageable
    ) {
        String categoryFilter = blankToNull(category);
        String searchFilter = blankToNull(search);

        Page<VaultEntryResponse> page = vaultEntryRepository
                .searchUserEntries(userId, categoryFilter, searchFilter, pageable)
                .map(this::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public VaultEntryResponse getEntryById(Long userId, Long entryId) {
        VaultEntry entry = findOwnedEntry(userId, entryId);
        return toResponse(entry);
    }

    @Transactional
    public VaultEntryResponse updateEntry(Long userId, Long entryId, VaultEntryUpdateRequest request) {
        VaultEntry entry = findOwnedEntry(userId, entryId);

        String newCiphertext = blankToNull(request.encryptedPassword());
        String newIv = blankToNull(request.encryptionIv());

        if ((newCiphertext == null) != (newIv == null)) {
            throw new InvalidCiphertextException(
                    "Both encryptedPassword and encryptionIv must be provided together when updating credentials"
            );
        }

        if (newCiphertext != null) {
            if (newIv == null) {
                throw new InvalidCiphertextException(
                        "Both encryptedPassword and encryptionIv must be provided together when updating credentials"
                );
            }
            validateCiphertextAndIv(newCiphertext, newIv);
            if (newIv.equals(entry.getEncryptionIv())
                    || vaultEntryRepository.existsByUserIdAndEncryptionIvAndIdNot(userId, newIv, entryId)) {
                throw new IvReuseException("A new unique 96-bit encryption IV is required when updating ciphertext");
            }
            entry.setEncryptedPassword(newCiphertext);
            entry.setEncryptionIv(newIv);
        }

        entry.setTitle(request.title().trim());
        entry.setWebsiteUrl(blankToNull(request.websiteUrl()));
        entry.setUsername(request.username().trim());
        entry.setCategory(normalizeCategory(request.category()));
        entry.setNotes(blankToNull(request.notes()));

        VaultEntry saved = vaultEntryRepository.save(entry);
        securityLogService.recordEvent(
                entry.getUser(),
                SecurityEventType.VAULT_ENTRY_UPDATED,
                "Updated vault record id=" + saved.getId() + " category=" + saved.getCategory()
        );
        return toResponse(saved);
    }

    @Transactional
    public void deleteEntry(Long userId, Long entryId) {
        VaultEntry entry = findOwnedEntry(userId, entryId);
        User owner = entry.getUser();
        vaultEntryRepository.delete(entry);
        securityLogService.recordEvent(
                owner,
                SecurityEventType.VAULT_ENTRY_DELETED,
                "Deleted vault record id=" + entryId
        );
    }

    private VaultEntry findOwnedEntry(Long userId, Long entryId) {
        return vaultEntryRepository.findByIdAndUserId(entryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vault record not found"));
    }

    private void validateCiphertextAndIv(String ciphertext, String iv) {
        if (!CryptoUtil.isValidBase64Iv96Bit(iv.trim())) {
            throw new InvalidCiphertextException(
                    "encryptionIv must be valid Base64 decoding to exactly 12 bytes (96 bits)"
            );
        }
        if (!CryptoUtil.isValidBase64Ciphertext(ciphertext.trim())) {
            throw new InvalidCiphertextException(
                    "encryptedPassword must be valid Base64 AES-256-GCM ciphertext with a 128-bit authentication tag"
            );
        }
    }

    private String normalizeCategory(String category) {
        String cleaned = blankToNull(category);
        return cleaned != null ? cleaned.toUpperCase() : DEFAULT_CATEGORY;
    }

    private String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private VaultEntryResponse toResponse(VaultEntry entry) {
        return new VaultEntryResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getWebsiteUrl(),
                entry.getUsername(),
                entry.getEncryptedPassword(),
                entry.getEncryptionIv(),
                entry.getCategory(),
                entry.getNotes(),
                entry.getCreatedAt(),
                entry.getUpdatedAt()
        );
    }
}
