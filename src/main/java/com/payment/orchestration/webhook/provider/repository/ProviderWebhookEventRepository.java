package com.payment.orchestration.webhook.provider.repository;

import com.payment.orchestration.webhook.provider.entity.ProviderWebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProviderWebhookEventRepository extends JpaRepository<ProviderWebhookEvent, UUID> {

    Optional<ProviderWebhookEvent> findByProviderCodeAndProviderEventId(
            String providerCode, String providerEventId);
}
