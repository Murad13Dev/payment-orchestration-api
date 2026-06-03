package com.payment.orchestration.payment.repository;

import com.payment.orchestration.payment.entity.RefundAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RefundAttemptRepository extends JpaRepository<RefundAttempt, UUID> {

    List<RefundAttempt> findByRefundIdOrderByCreatedAtAsc(UUID refundId);
}
