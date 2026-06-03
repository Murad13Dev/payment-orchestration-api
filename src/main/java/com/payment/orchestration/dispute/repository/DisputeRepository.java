package com.payment.orchestration.dispute.repository;

import com.payment.orchestration.dispute.entity.Dispute;
import com.payment.orchestration.dispute.enums.DisputeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface DisputeRepository extends JpaRepository<Dispute, UUID> {

    @Query("""
            SELECT COUNT(d) FROM Dispute d
            WHERE d.status NOT IN (
                com.payment.orchestration.dispute.enums.DisputeStatus.WON,
                com.payment.orchestration.dispute.enums.DisputeStatus.LOST,
                com.payment.orchestration.dispute.enums.DisputeStatus.CLOSED
            )
            """)
    long countActive();

    @Query("""
            SELECT d FROM Dispute d
            JOIN FETCH d.payment
            JOIN FETCH d.shop
            WHERE (:status IS NULL OR d.status = :status)
              AND (:shopId IS NULL OR d.shop.id = :shopId)
            ORDER BY d.createdAt DESC
            """)
    Page<Dispute> findWithFilters(@Param("status") DisputeStatus status,
                                   @Param("shopId") UUID shopId,
                                   Pageable pageable);
}
