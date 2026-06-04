package com.payment.orchestration.ledger.repository;

import com.payment.orchestration.ledger.entity.LedgerEntry;
import com.payment.orchestration.ledger.enums.LedgerReferenceType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {

    List<LedgerEntry> findByAccountIdOrderByCreatedAtDesc(UUID accountId);

    List<LedgerEntry> findByReferenceIdAndReferenceType(UUID referenceId, LedgerReferenceType referenceType);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM LedgerEntry e WHERE e.accountId = :accountId")
    Long sumByAccountId(@Param("accountId") UUID accountId);

    // ── Consistency check queries ─────────────────────────────────────────────

    /** SUCCEEDED payments with no PAYMENT ledger entry. */
    @Query(value = """
            SELECT p.id FROM payments p
            WHERE p.status = 'SUCCEEDED'
              AND NOT EXISTS (
                SELECT 1 FROM ledger_entries le
                WHERE le.reference_id = p.id
                  AND le.reference_type = 'PAYMENT'
              )
            LIMIT :limit
            """, nativeQuery = true)
    List<UUID> findPaymentsWithoutLedgerEntry(@Param("limit") int limit);

    /** SUCCEEDED refunds with no REFUND ledger entry. */
    @Query(value = """
            SELECT r.id FROM refunds r
            WHERE r.status = 'SUCCEEDED'
              AND NOT EXISTS (
                SELECT 1 FROM ledger_entries le
                WHERE le.reference_id = r.id
                  AND le.reference_type = 'REFUND'
              )
            LIMIT :limit
            """, nativeQuery = true)
    List<UUID> findRefundsWithoutLedgerEntry(@Param("limit") int limit);
}
