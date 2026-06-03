package com.payment.orchestration.settlement.entity;

import com.payment.orchestration.settlement.enums.SettlementStatus;
import com.payment.orchestration.shop.entity.Shop;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "settlements")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SettlementStatus status = SettlementStatus.DRAFT;

    @Column(nullable = false)
    private LocalDateTime periodFrom;

    @Column(nullable = false)
    private LocalDateTime periodTo;

    @Column(nullable = false)
    @Builder.Default
    private Long totalGrossAmount = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long totalFees = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long totalRefunds = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long netAmount = 0L;

    @Column(nullable = false)
    @Builder.Default
    private int paymentCount = 0;

    @Column(length = 1000)
    private String notes;

    private UUID createdBy;

    private LocalDateTime confirmedAt;
    private LocalDateTime paidAt;
    private LocalDateTime cancelledAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
