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
