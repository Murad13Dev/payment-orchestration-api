package com.payment.orchestration.settlement.repository;

import com.payment.orchestration.settlement.entity.Settlement;
import com.payment.orchestration.settlement.enums.SettlementStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {

    @Query("""
            SELECT s FROM Settlement s
            JOIN FETCH s.shop
            WHERE (:shopId IS NULL OR s.shop.id = :shopId)
              AND (:status IS NULL OR s.status = :status)
              AND (:currency IS NULL OR s.currency = :currency)
            ORDER BY s.createdAt DESC
            """)
    Page<Settlement> findWithFilters(@Param("shopId") UUID shopId,
                                     @Param("status") SettlementStatus status,
                                     @Param("currency") String currency,
                                     Pageable pageable);
}
