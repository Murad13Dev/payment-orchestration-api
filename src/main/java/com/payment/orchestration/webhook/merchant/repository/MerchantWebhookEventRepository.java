package com.payment.orchestration.webhook.merchant.repository;

import com.payment.orchestration.webhook.merchant.entity.MerchantWebhookEvent;
import com.payment.orchestration.webhook.merchant.enums.MerchantWebhookStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MerchantWebhookEventRepository extends JpaRepository<MerchantWebhookEvent, UUID> {

    List<MerchantWebhookEvent> findByPaymentIdOrderByCreatedAtDesc(UUID paymentId);

    Page<MerchantWebhookEvent> findByStatusIn(Collection<MerchantWebhookStatus> statuses, Pageable pageable);

    long countByStatus(MerchantWebhookStatus status);

    @Modifying
    @Query("""
            UPDATE MerchantWebhookEvent e
            SET e.responseBody = NULL
            WHERE e.createdAt < :cutoff
              AND e.responseBody IS NOT NULL
            """)
    int clearResponseBodyOlderThan(@Param("cutoff") LocalDateTime cutoff);

    /** Used by background job (EPIC 38) to pick up retryable events. */
    @Query("""
            SELECT w FROM MerchantWebhookEvent w
            WHERE w.status = :status
              AND w.nextRetryAt <= :now
            ORDER BY w.nextRetryAt ASC
            """)
    List<MerchantWebhookEvent> findRetryable(@Param("status") MerchantWebhookStatus status,
                                              @Param("now") LocalDateTime now);
}
