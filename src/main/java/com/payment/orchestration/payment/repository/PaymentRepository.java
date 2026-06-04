package com.payment.orchestration.payment.repository;

import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByShopIdAndMerchantOrderId(UUID shopId, String merchantOrderId);

    @Query("""
            SELECT p FROM Payment p
            WHERE p.shop.id = :shopId
              AND (:status IS NULL OR p.status = :status)
            ORDER BY p.createdAt DESC
            """)
    Page<Payment> findByShopWithFilters(@Param("shopId") UUID shopId,
                                        @Param("status") PaymentStatus status,
                                        Pageable pageable);

    @Query("""
            SELECT p FROM Payment p
            JOIN FETCH p.shop
            WHERE (:shopId IS NULL OR p.shop.id = :shopId)
              AND (:status IS NULL OR p.status = :status)
              AND (:currency IS NULL OR p.currency = :currency)
              AND (:dateFrom IS NULL OR p.createdAt >= :dateFrom)
              AND (:dateTo IS NULL OR p.createdAt <= :dateTo)
            ORDER BY p.createdAt DESC
            """)
    org.springframework.data.domain.Page<Payment> findAllForAdmin(
            @Param("shopId") UUID shopId,
            @Param("status") PaymentStatus status,
            @Param("currency") String currency,
            @Param("dateFrom") java.time.LocalDateTime dateFrom,
            @Param("dateTo")   java.time.LocalDateTime dateTo,
            org.springframework.data.domain.Pageable pageable);

    @Query("""
            SELECT p.status, COUNT(p)
            FROM Payment p
            WHERE p.createdAt >= :dayStart
            GROUP BY p.status
            """)
    List<Object[]> countByStatusSince(@Param("dayStart") LocalDateTime dayStart);

    @Query("""
            SELECT COUNT(p) FROM Payment p
            WHERE p.status = com.payment.orchestration.payment.enums.PaymentStatus.IN_PROGRESS
            """)
    long countProcessing();

    @Query("""
            SELECT p FROM Payment p
            WHERE p.createdAt < :cutoff
              AND p.customerEmail IS NOT NULL
            ORDER BY p.createdAt ASC
            """)
    List<Payment> findPiiRetentionCandidates(@Param("cutoff") LocalDateTime cutoff);

    @Query("""
            SELECT p FROM Payment p
            JOIN FETCH p.shop
            WHERE p.createdAt >= :from AND p.createdAt <= :to
              AND (:shopId IS NULL OR p.shop.id = :shopId)
              AND (:status IS NULL OR p.status = :status)
              AND (:currency IS NULL OR p.currency = :currency)
            ORDER BY p.createdAt DESC
            """)
    org.springframework.data.domain.Page<Payment> findForReport(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("shopId") UUID shopId,
            @Param("status") PaymentStatus status,
            @Param("currency") String currency,
            org.springframework.data.domain.Pageable pageable);

    @Query("""
            SELECT p FROM Payment p
            JOIN FETCH p.shop
            WHERE p.status = com.payment.orchestration.payment.enums.PaymentStatus.IN_PROGRESS
              AND p.updatedAt <= :cutoff
            """)
    List<Payment> findStuckInProgress(@Param("cutoff") LocalDateTime cutoff);

    @Query("""
            SELECT p FROM Payment p
            JOIN FETCH p.shop
            WHERE p.status = com.payment.orchestration.payment.enums.PaymentStatus.IN_PROGRESS
              AND p.updatedAt <= :cutoff
            """)
    Page<Payment> findStuckInProgressPaged(@Param("cutoff") LocalDateTime cutoff, Pageable pageable);

    /** SUCCEEDED payments older than :days days with no settlement item. */
    @Query(value = """
            SELECT p.id FROM payments p
            WHERE p.status = 'SUCCEEDED'
              AND p.created_at < NOW() - INTERVAL '1 day' * :days
              AND NOT EXISTS (
                SELECT 1 FROM settlement_items si
                WHERE si.reference_id = p.id
                  AND si.reference_type = 'PAYMENT'
              )
            LIMIT :limit
            """, nativeQuery = true)
    List<UUID> findOldUnsettledPayments(@Param("days") int days, @Param("limit") int limit);

    @Query("""
            SELECT p FROM Payment p
            WHERE p.shop.id = :shopId
              AND p.currency = :currency
              AND p.status = com.payment.orchestration.payment.enums.PaymentStatus.SUCCEEDED
              AND p.createdAt >= :from
              AND p.createdAt <= :to
              AND NOT EXISTS (
                  SELECT si FROM com.payment.orchestration.settlement.entity.SettlementItem si
                  WHERE si.referenceId = p.id
                    AND si.referenceType = com.payment.orchestration.settlement.enums.SettlementItemType.PAYMENT
              )
            ORDER BY p.createdAt ASC
            """)
    List<Payment> findUnsettled(@Param("shopId") UUID shopId,
                                @Param("currency") String currency,
                                @Param("from") LocalDateTime from,
                                @Param("to") LocalDateTime to);
}
