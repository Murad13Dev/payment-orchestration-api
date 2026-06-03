package com.payment.orchestration.provider.repository;

import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.provider.entity.Provider;
import com.payment.orchestration.provider.enums.ProviderType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProviderRepository extends JpaRepository<Provider, UUID> {

    @Query("SELECT p FROM Provider p JOIN FETCH p.businessEntity WHERE p.businessEntity.id = :beId")
    Optional<Provider> findByBusinessEntityId(@Param("beId") UUID beId);

    @Query("""
            SELECT p FROM Provider p
            JOIN FETCH p.businessEntity be
            WHERE (:status IS NULL OR be.status = :status)
              AND (:type IS NULL OR p.providerType = :type)
              AND LOWER(be.name) LIKE :search
            """)
    Page<Provider> findAllWithFilters(@Param("status") BusinessEntityStatus status,
                                      @Param("type") ProviderType type,
                                      @Param("search") String search,
                                      Pageable pageable);
}
