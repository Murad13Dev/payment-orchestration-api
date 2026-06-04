package com.payment.orchestration.webhook.provider.repository;

import com.payment.orchestration.webhook.provider.entity.ProviderWebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface ProviderWebhookEventRepository extends JpaRepository<ProviderWebhookEvent, UUID> {

    Optional<ProviderWebhookEvent> findByProviderCodeAndProviderEventId(
            String providerCode, String providerEventId);

    @Modifying
    @Query("""
            UPDATE ProviderWebhookEvent e
            SET e.rawBody = NULL, e.rawHeaders = NULL
            WHERE e.receivedAt < :cutoff
              AND (e.rawBody IS NOT NULL OR e.rawHeaders IS NOT NULL)
            """)
    int clearRawPayloadOlderThan(@Param("cutoff") LocalDateTime cutoff);
}
