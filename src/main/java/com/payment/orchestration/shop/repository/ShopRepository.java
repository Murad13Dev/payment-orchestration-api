package com.payment.orchestration.shop.repository;

import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.shop.enums.ShopStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ShopRepository extends JpaRepository<Shop, UUID> {

    List<Shop> findByMerchantId(UUID merchantId);

    long countByStatus(ShopStatus status);

    @Query("""
            SELECT COUNT(DISTINCT s) FROM Shop s
            WHERE NOT EXISTS (
                SELECT c FROM ShopConnector c
                WHERE c.shop = s
                  AND c.status = com.payment.orchestration.connector.enums.ConnectorStatus.ACTIVE
            )
            """)
    long countShopsWithoutActiveConnector();

    @Query("""
            SELECT COUNT(DISTINCT s) FROM Shop s
            WHERE s.status = com.payment.orchestration.shop.enums.ShopStatus.ACTIVE
              AND NOT EXISTS (
                SELECT k FROM ShopApiKey k
                WHERE k.shop = s
                  AND k.status = com.payment.orchestration.apikey.enums.ApiKeyStatus.ACTIVE
              )
            """)
    long countActiveShopsWithoutApiKey();

    @Query("SELECT COUNT(s) FROM Shop s WHERE s.webhookUrl IS NULL OR s.webhookUrl = ''")
    long countShopsMissingWebhook();

    @Query("SELECT COUNT(s) FROM Shop s WHERE s.returnUrl IS NULL OR s.returnUrl = ''")
    long countShopsMissingReturnUrl();

    @Query("""
            SELECT s FROM Shop s
            JOIN FETCH s.merchant m
            JOIN FETCH m.businessEntity
            WHERE (:status IS NULL OR s.status = :status)
              AND LOWER(s.name) LIKE :search
            """)
    Page<Shop> findAllWithFilters(@Param("status") ShopStatus status,
                                  @Param("search") String search,
                                  Pageable pageable);

    @Query("""
            SELECT s FROM Shop s
            JOIN FETCH s.merchant m
            JOIN FETCH m.businessEntity
            WHERE m.id = :merchantId
              AND (:status IS NULL OR s.status = :status)
              AND LOWER(s.name) LIKE :search
            """)
    Page<Shop> findAllByMerchantWithFilters(@Param("merchantId") UUID merchantId,
                                            @Param("status") ShopStatus status,
                                            @Param("search") String search,
                                            Pageable pageable);
}
