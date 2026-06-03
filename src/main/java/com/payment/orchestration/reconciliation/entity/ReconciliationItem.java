package com.payment.orchestration.reconciliation.entity;

import com.payment.orchestration.reconciliation.enums.MatchStatus;
import com.payment.orchestration.reconciliation.enums.ReviewStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reconciliation_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconciliationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_id", nullable = false)
    private ReconciliationImport reconciliationImport;

    @Column(length = 255)
    private String providerRef;

    private Long   providerAmount;

    @Column(length = 3)
    private String providerCurrency;

    @Column(length = 100)
    private String providerStatus;

    private UUID   internalPaymentId;
    private Long   internalAmount;

    @Column(length = 30)
    private String internalStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchStatus matchStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ReviewStatus reviewStatus = ReviewStatus.PENDING;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
