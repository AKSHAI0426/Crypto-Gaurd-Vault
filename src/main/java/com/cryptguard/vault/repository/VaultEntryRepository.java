package com.cryptguard.vault.repository;

import com.cryptguard.vault.entity.VaultEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VaultEntryRepository extends JpaRepository<VaultEntry, Long> {

    Optional<VaultEntry> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndEncryptionIv(Long userId, String encryptionIv);

    boolean existsByUserIdAndEncryptionIvAndIdNot(Long userId, String encryptionIv, Long id);

    @Query("""
            SELECT v FROM VaultEntry v
            WHERE v.user.id = :userId
              AND (:category IS NULL OR LOWER(v.category) = LOWER(:category))
              AND (:search IS NULL
                   OR LOWER(v.title) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(v.username) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(v.websiteUrl, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(v.category) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<VaultEntry> searchUserEntries(
            @Param("userId") Long userId,
            @Param("category") String category,
            @Param("search") String search,
            Pageable pageable
    );
}
