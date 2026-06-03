package com.payment.orchestration.ledger.repository;

import com.payment.orchestration.ledger.entity.LedgerEntry;
import com.payment.orchestration.ledger.enums.LedgerReferenceType;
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
}
