package com.payment.orchestration.settlement.repository;

import com.payment.orchestration.settlement.entity.SettlementItem;
import com.payment.orchestration.settlement.enums.SettlementItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SettlementItemRepository extends JpaRepository<SettlementItem, UUID> {

    List<SettlementItem> findBySettlementIdOrderByCreatedAtAsc(UUID settlementId);

    boolean existsByReferenceIdAndReferenceType(UUID referenceId, SettlementItemType type);

    /** Payments that appear in more than one settlement. */
    @Query(value = """
            SELECT si.reference_id FROM settlement_items si
            WHERE si.reference_type = 'PAYMENT'
            GROUP BY si.reference_id
            HAVING COUNT(DISTINCT si.settlement_id) > 1
            LIMIT :limit
            """, nativeQuery = true)
    List<UUID> findPaymentsInMultipleSettlements(@Param("limit") int limit);
}
