package com.payment.orchestration.fee.entity;

import com.payment.orchestration.fee.enums.FeeReferenceType;
import com.payment.orchestration.fee.enums.FeeType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment_fees")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentFee {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID referenceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeeReferenceType referenceType;

    private UUID connectorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeeType feeType;

    /** Original amount before fee deduction (cents) */
    @Column(nullable = false)
    private Long grossAmount;

    /** Calculated fee (cents) */
    @Column(nullable = false)
    private Long feeAmount;

    /** grossAmount - feeAmount (cents) */
    @Column(nullable = false)
    private Long netAmount;

    /** Commission percentage applied */
    @Column(precision = 7, scale = 4)
    private BigDecimal feePercent;

    /** Minimum fee threshold in cents */
    private Long minFeeCents;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
