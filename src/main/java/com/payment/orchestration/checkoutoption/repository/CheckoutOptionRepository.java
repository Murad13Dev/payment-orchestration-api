package com.payment.orchestration.checkoutoption.repository;

import com.payment.orchestration.checkoutoption.entity.CheckoutOption;
import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CheckoutOptionRepository extends JpaRepository<CheckoutOption, UUID> {

    @Query("""
            SELECT o FROM CheckoutOption o
            JOIN FETCH o.shop s
            JOIN FETCH s.merchant m
            JOIN FETCH m.businessEntity
            WHERE (:status IS NULL OR o.status = :status)
            ORDER BY o.sortOrder ASC
            """)
    Page<CheckoutOption> findAllWithFilters(@Param("status") CheckoutOptionStatus status,
                                            Pageable pageable);

    @Query("""
            SELECT o FROM CheckoutOption o
            JOIN FETCH o.shop s
            JOIN FETCH s.merchant m
            JOIN FETCH m.businessEntity
            WHERE s.id = :shopId
              AND (:status IS NULL OR o.status = :status)
            ORDER BY o.sortOrder ASC
            """)
    Page<CheckoutOption> findAllByShopWithFilters(@Param("shopId") UUID shopId,
                                                   @Param("status") CheckoutOptionStatus status,
                                                   Pageable pageable);

    @Query("""
            SELECT o FROM CheckoutOption o
            LEFT JOIN FETCH o.additionalFields
            JOIN FETCH o.shop
            WHERE o.id = :id
            """)
    Optional<CheckoutOption> findByIdWithFields(@Param("id") UUID id);

    @Query("""
            SELECT COUNT(o) FROM CheckoutOption o
            WHERE o.status = com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus.ENABLED
              AND o.connector IS NULL
            """)
    long countEnabledWithoutConnector();
}
