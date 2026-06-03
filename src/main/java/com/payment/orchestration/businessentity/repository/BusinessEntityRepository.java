package com.payment.orchestration.businessentity.repository;

import com.payment.orchestration.businessentity.entity.BusinessEntity;
import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BusinessEntityRepository extends JpaRepository<BusinessEntity, UUID> {
    boolean existsByContactEmail(String contactEmail);
    Page<BusinessEntity> findByStatus(BusinessEntityStatus status, Pageable pageable);
}
