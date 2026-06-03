package com.payment.orchestration.reconciliation.repository;

import com.payment.orchestration.reconciliation.entity.ReconciliationImport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReconciliationImportRepository extends JpaRepository<ReconciliationImport, UUID> {

    Page<ReconciliationImport> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
