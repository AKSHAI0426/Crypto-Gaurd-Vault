package com.cryptguard.vault.repository;

import com.cryptguard.vault.entity.SecurityEventType;
import com.cryptguard.vault.entity.SecurityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecurityLogRepository extends JpaRepository<SecurityLog, Long> {

    Page<SecurityLog> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<SecurityLog> findByEventTypeOrderByCreatedAtDesc(SecurityEventType eventType, Pageable pageable);

    Page<SecurityLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
