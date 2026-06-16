package com.payment.orchestration.businessentity.repository;

import com.payment.orchestration.businessentity.entity.BusinessEntity;
import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.businessentity.enums.EntityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface BusinessEntityRepository extends JpaRepository<BusinessEntity, UUID> {

    boolean existsByContactEmail(String contactEmail);

    long countByEntityType(EntityType entityType);

    Optional<BusinessEntity> findById(UUID id);

    @Query(value = """
            SELECT be FROM BusinessEntity be
            LEFT JOIN FETCH be.merchant
            LEFT JOIN FETCH be.provider
            WHERE (:entityType IS NULL OR be.entityType = :entityType)
              AND (:status IS NULL OR be.status = :status)
              AND LOWER(be.name) LIKE :search
            """,
           countQuery = """
            SELECT COUNT(be) FROM BusinessEntity be
            WHERE (:entityType IS NULL OR be.entityType = :entityType)
              AND (:status IS NULL OR be.status = :status)
              AND LOWER(be.name) LIKE :search
            """)
    Page<BusinessEntity> findAllForListing(@Param("entityType") EntityType entityType,
                                           @Param("status") BusinessEntityStatus status,
                                           @Param("search") String search,
                                           Pageable pageable);
}
