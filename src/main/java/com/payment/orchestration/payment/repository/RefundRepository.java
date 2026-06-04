package com.payment.orchestration.payment.repository;

import com.payment.orchestration.payment.entity.Refund;
import com.payment.orchestration.payment.enums.RefundStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {

    List<Refund> findByPaymentIdOrderByCreatedAtDesc(UUID paymentId);

    Page<Refund> findByStatusIn(Collection<RefundStatus> statuses, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(r.amount), 0)
            FROM Refund r
            WHERE r.payment.id = :paymentId
              AND r.status = com.payment.orchestration.payment.enums.RefundStatus.SUCCEEDED
            """)
    Long sumSucceededByPaymentId(@Param("paymentId") UUID paymentId);

    @Query("""
            SELECT r FROM Refund r
            JOIN FETCH r.payment p
            JOIN FETCH p.shop
            WHERE r.createdAt >= :from AND r.createdAt <= :to
              AND (:shopId IS NULL OR p.shop.id = :shopId)
              AND (:status IS NULL OR r.status = :status)
            ORDER BY r.createdAt DESC
            """)
    List<Refund> findForReport(
            @Param("from") java.time.LocalDateTime from,
            @Param("to") java.time.LocalDateTime to,
            @Param("shopId") UUID shopId,
            @Param("status") com.payment.orchestration.payment.enums.RefundStatus status);
}
