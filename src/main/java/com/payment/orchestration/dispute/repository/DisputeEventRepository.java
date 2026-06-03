package com.payment.orchestration.dispute.repository;

import com.payment.orchestration.dispute.entity.DisputeEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DisputeEventRepository extends JpaRepository<DisputeEvent, UUID> {

    List<DisputeEvent> findByDisputeIdOrderByCreatedAtAsc(UUID disputeId);
}
