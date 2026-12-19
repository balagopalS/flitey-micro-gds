package com.flitey.flitey_micro_gds.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Holds an isolated, uncommitted working state for either a new booking
 * or a modification to an existing PNR.
 */
@Entity
@Table(name = "booking_sessions")
@Getter
@Setter
@NoArgsConstructor
public class BookingSessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_type", nullable = false, length = 20)
    private SessionType sessionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SessionStatus status;

    @Column(name = "target_pnr", length = 6)
    private String targetPnr;

    @Column(name = "base_version")
    private Long baseVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "working_state", nullable = false, columnDefinition = "jsonb")
    private String workingState;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "original_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal originalTotal;

    @Column(name = "working_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal workingTotal;

    @Column(name = "adjustment_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal adjustmentAmount;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
