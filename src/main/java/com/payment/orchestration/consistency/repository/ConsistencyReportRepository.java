package com.payment.orchestration.consistency.repository;

import com.payment.orchestration.consistency.entity.ConsistencyReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ConsistencyReportRepository extends JpaRepository<ConsistencyReport, UUID> {

    Page<ConsistencyReport> findAllByOrderByRunAtDesc(Pageable pageable);

    @Query("SELECT r FROM ConsistencyReport r ORDER BY r.runAt DESC LIMIT 1")
    Optional<ConsistencyReport> findLatest();
}
