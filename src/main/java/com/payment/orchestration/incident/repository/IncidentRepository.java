package com.payment.orchestration.incident.repository;

import com.payment.orchestration.incident.entity.Incident;
import com.payment.orchestration.incident.enums.IncidentStatus;
import com.payment.orchestration.incident.enums.IncidentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface IncidentRepository extends JpaRepository<Incident, UUID> {

    Page<Incident> findByStatusInOrderByCreatedAtDesc(List<IncidentStatus> statuses, Pageable pageable);

    Page<Incident> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByStatus(IncidentStatus status);

    boolean existsByIncidentTypeAndStatusIn(IncidentType type, List<IncidentStatus> statuses);
}
