package com.payment.orchestration.webhook.merchant.repository;

import com.payment.orchestration.webhook.merchant.entity.MerchantWebhookEvent;
import com.payment.orchestration.webhook.merchant.enums.MerchantWebhookStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface MerchantWebhookEventRepository extends JpaRepository<MerchantWebhookEvent, UUID> {

    List<MerchantWebhookEvent> findByPaymentIdOrderByCreatedAtDesc(UUID paymentId);

    long countByStatus(MerchantWebhookStatus status);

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
