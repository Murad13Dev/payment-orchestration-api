package com.payment.orchestration.merchant.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKey, UUID> {

    Optional<IdempotencyKey> findByApiKeyIdAndIdempotencyKey(UUID apiKeyId, String idempotencyKey);
}
