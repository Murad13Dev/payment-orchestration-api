package com.payment.orchestration.merchant.repository;

import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.merchant.entity.Merchant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface MerchantRepository extends JpaRepository<Merchant, UUID> {

    @Query("SELECT m FROM Merchant m JOIN FETCH m.businessEntity WHERE m.businessEntity.id = :beId")
    Optional<Merchant> findByBusinessEntityId(@Param("beId") UUID beId);

    @Query("""
            SELECT m FROM Merchant m
            JOIN FETCH m.businessEntity be
            WHERE (:status IS NULL OR be.status = :status)
              AND LOWER(be.name) LIKE :search
            """)
    Page<Merchant> findAllWithFilters(@Param("status") BusinessEntityStatus status,
                                      @Param("search") String search,
                                      Pageable pageable);
}
