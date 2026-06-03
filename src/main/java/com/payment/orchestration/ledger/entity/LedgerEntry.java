package com.payment.orchestration.ledger.entity;

import com.payment.orchestration.ledger.enums.LedgerEntryType;
import com.payment.orchestration.ledger.enums.LedgerReferenceType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Immutable ledger entry — no @Setter, no updatedAt.
 * Corrections are made by creating new entries, never editing existing ones.
 */
@Entity
@Table(name = "ledger_entries")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LedgerEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID accountId;

    /** Positive = credit (money in), Negative = debit (money out). In cents. */
    @Column(nullable = false)
    private Long amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LedgerEntryType entryType;

    private UUID referenceId;

    @Enumerated(EnumType.STRING)
    private LedgerReferenceType referenceType;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
