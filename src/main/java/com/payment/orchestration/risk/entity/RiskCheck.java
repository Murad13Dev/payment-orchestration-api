package com.payment.orchestration.risk.entity;

import com.payment.orchestration.common.converter.JsonMapConverter;
import com.payment.orchestration.risk.enums.RiskDecision;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "risk_checks")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID paymentId;

    @Column(nullable = false)
    private UUID shopId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskDecision riskDecision;

    @Convert(converter = JsonMapConverter.class)
    @Column(columnDefinition = "JSONB")
    private Map<String, Object> triggeredRules;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); }
}
