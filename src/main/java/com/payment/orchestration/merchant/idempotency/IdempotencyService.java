package com.payment.orchestration.merchant.idempotency;

import com.payment.orchestration.apikey.repository.ShopApiKeyRepository;
import com.payment.orchestration.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyKeyRepository repository;
    private final ShopApiKeyRepository     apiKeyRepository;
    private final ShopRepository           shopRepository;

    public enum CheckResult { PROCEED, RETURN_CACHED, IN_PROGRESS, HASH_MISMATCH }

    public record CheckOutcome(CheckResult result, IdempotencyKey record) {}

    /**
     * Atomically checks or creates an idempotency record.
     *
     * PROCEED      → new key, caller should process and then call complete()
     * RETURN_CACHED → same key + same body hash, already completed — return cached response
     * IN_PROGRESS  → same key + same body hash, still processing (concurrent request)
     * HASH_MISMATCH → same key but different body — reject
     */
    @Transactional
    public CheckOutcome checkOrCreate(UUID apiKeyId, UUID shopId, String idempotencyKey, byte[] body) {
        String hash = sha256Hex(body);

        Optional<IdempotencyKey> existing = repository.findByApiKeyIdAndIdempotencyKey(apiKeyId, idempotencyKey);
        if (existing.isPresent()) {
            IdempotencyKey record = existing.get();
            if (!record.getRequestHash().equals(hash)) {
                return new CheckOutcome(CheckResult.HASH_MISMATCH, record);
            }
            if (record.getStatus() == IdempotencyStatus.COMPLETED) {
                return new CheckOutcome(CheckResult.RETURN_CACHED, record);
            }
            return new CheckOutcome(CheckResult.IN_PROGRESS, record);
        }

        try {
            IdempotencyKey newRecord = IdempotencyKey.builder()
                    .apiKey(apiKeyRepository.getReferenceById(apiKeyId))
                    .shop(shopRepository.getReferenceById(shopId))
                    .idempotencyKey(idempotencyKey)
                    .requestHash(hash)
                    .status(IdempotencyStatus.PROCESSING)
                    .build();
            return new CheckOutcome(CheckResult.PROCEED, repository.save(newRecord));
        } catch (DataIntegrityViolationException e) {
            // Concurrent insert hit the unique constraint — re-read and return result
            IdempotencyKey race = repository.findByApiKeyIdAndIdempotencyKey(apiKeyId, idempotencyKey)
                    .orElseThrow();
            return new CheckOutcome(CheckResult.IN_PROGRESS, race);
        }
    }

    @Transactional
    public void complete(UUID recordId, int httpStatus, String responseBody) {
        repository.findById(recordId).ifPresent(record -> {
            record.setStatus(IdempotencyStatus.COMPLETED);
            record.setResponseStatus(httpStatus);
            record.setResponseBody(responseBody);
            repository.save(record);
        });
    }

    private String sha256Hex(byte[] data) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(data);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
