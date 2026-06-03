package com.payment.orchestration.reconciliation.repository;

import com.payment.orchestration.reconciliation.entity.ReconciliationItem;
import com.payment.orchestration.reconciliation.enums.MatchStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ReconciliationItemRepository extends JpaRepository<ReconciliationItem, UUID> {

    @Query("""
            SELECT i FROM ReconciliationItem i
            WHERE i.reconciliationImport.id = :importId
              AND (:matchStatus IS NULL OR i.matchStatus = :matchStatus)
            ORDER BY i.matchStatus ASC, i.createdAt ASC
            """)
    Page<ReconciliationItem> findByImport(@Param("importId") UUID importId,
                                           @Param("matchStatus") MatchStatus matchStatus,
                                           Pageable pageable);

    @Query("""
            SELECT i FROM ReconciliationItem i
            WHERE (:importId IS NULL OR i.reconciliationImport.id = :importId)
              AND i.matchStatus != com.payment.orchestration.reconciliation.enums.MatchStatus.MATCHED
            ORDER BY i.matchStatus ASC, i.createdAt ASC
            """)
    Page<ReconciliationItem> findMismatches(@Param("importId") UUID importId, Pageable pageable);
}
