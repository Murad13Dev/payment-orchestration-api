package com.payment.orchestration.settlement.repository;

import com.payment.orchestration.settlement.entity.SettlementItem;
import com.payment.orchestration.settlement.enums.SettlementItemType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SettlementItemRepository extends JpaRepository<SettlementItem, UUID> {

    List<SettlementItem> findBySettlementIdOrderByCreatedAtAsc(UUID settlementId);

    boolean existsByReferenceIdAndReferenceType(UUID referenceId, SettlementItemType type);
}
