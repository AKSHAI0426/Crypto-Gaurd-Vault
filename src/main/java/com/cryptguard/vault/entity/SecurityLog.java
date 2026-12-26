package com.cryptguard.vault.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Table(
        name = "security_logs",
        indexes = {
                @Index(name = "idx_security_logs_user_id", columnList = "user_id"),
                @Index(name = "idx_security_logs_event_type", columnList = "event_type"),
                @Index(name = "idx_security_logs_created_at", columnList = "created_at")
        }
)
@EntityListeners(AuditingEntityListener.class)
public class SecurityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 64)
    private SecurityEventType eventType;

    @Column(name = "event_description", nullable = false, length = 500)
    private String eventDescription;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public SecurityLog() {
    }

    public SecurityLog(User user, SecurityEventType eventType, String eventDescription) {
        this.user = user;
        this.eventType = eventType;
        this.eventDescription = eventDescription;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public SecurityEventType getEventType() {
        return eventType;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
