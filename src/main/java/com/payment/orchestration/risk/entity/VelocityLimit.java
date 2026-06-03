package com.payment.orchestration.risk.entity;

import com.payment.orchestration.risk.enums.RiskDecision;
import com.payment.orchestration.risk.enums.VelocityDimension;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "velocity_limits")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VelocityLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** NULL = global limit */
    private UUID shopId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VelocityDimension dimension;

    @Column(nullable = false)
    @Builder.Default
    private int maxAttempts = 10;

    @Column(nullable = false)
    @Builder.Default
    private int windowMinutes = 60;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RiskDecision riskDecision = RiskDecision.BLOCK;

    @Column(nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); }
}
