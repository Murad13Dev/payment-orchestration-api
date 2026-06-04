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
            WHERE (:status IS NULL OR k.status = :status)
            """)
    Page<ShopApiKey> findAllWithFilters(@Param("status") ApiKeyStatus status,
                                        Pageable pageable);

    @Query("""
            SELECT k FROM ShopApiKey k
            JOIN FETCH k.shop s
            JOIN FETCH s.merchant m
            JOIN FETCH m.businessEntity
            WHERE s.id = :shopId
              AND (:status IS NULL OR k.status = :status)
            """)
    Page<ShopApiKey> findAllByShopWithFilters(@Param("shopId") UUID shopId,
                                              @Param("status") ApiKeyStatus status,
                                              Pageable pageable);

    Optional<ShopApiKey> findBySecretHash(String secretHash);

    boolean existsByShopIdAndStatus(UUID shopId, ApiKeyStatus status);

    @Query("""
            SELECT k FROM ShopApiKey k
            JOIN FETCH k.shop s
            WHERE k.publicKey = :publicKey
            """)
    Optional<ShopApiKey> findByPublicKeyWithShop(@Param("publicKey") String publicKey);
}
