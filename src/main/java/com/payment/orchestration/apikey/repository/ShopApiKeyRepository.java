package com.payment.orchestration.apikey.repository;

import com.payment.orchestration.apikey.entity.ShopApiKey;
import com.payment.orchestration.apikey.enums.ApiKeyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ShopApiKeyRepository extends JpaRepository<ShopApiKey, UUID> {

    @Query("""
            SELECT k FROM ShopApiKey k
            JOIN FETCH k.shop s
            JOIN FETCH s.merchant m
            JOIN FETCH m.businessEntity
            WHERE (:shopId IS NULL OR s.id = :shopId)
              AND (:status IS NULL OR k.status = :status)
            """)
    Page<ShopApiKey> findAllWithFilters(@Param("shopId") UUID shopId,
                                        @Param("status") ApiKeyStatus status,
                                        Pageable pageable);

    // Used at payment processing time to verify an incoming API key
    Optional<ShopApiKey> findBySecretHash(String secretHash);
}
