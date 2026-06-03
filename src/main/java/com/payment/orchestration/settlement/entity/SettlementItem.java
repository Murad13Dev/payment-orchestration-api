package com.payment.orchestration.settlement.entity;

import com.payment.orchestration.settlement.enums.SettlementItemType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "settlement_items")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettlementItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id", nullable = false)
    private Settlement settlement;

    @Column(nullable = false)
    private UUID referenceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SettlementItemType referenceType;

    @Column(nullable = false)
    @Builder.Default
    private Long grossAmount = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long feeAmount = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long refundAmount = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long netAmount = 0L;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
