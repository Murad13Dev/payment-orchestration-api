package com.payment.orchestration.ledger.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Materialized running balance for an account.
 * Only LedgerService may update this — never mutate directly from outside.
 */
@Entity
@Table(name = "balances")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Balance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID accountId;

    /** Running sum of all ledger entries for this account. In cents. */
    @Column(nullable = false)
    @Builder.Default
    private Long balance = 0L;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public void credit(Long amount) {
        this.balance += amount;
        this.updatedAt = LocalDateTime.now();
    }

    public void debit(Long amount) {
        this.balance -= amount;
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    void prePersist() {
        updatedAt = LocalDateTime.now();
    }
}
