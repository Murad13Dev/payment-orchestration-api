package com.payment.orchestration.risk.repository;

import com.payment.orchestration.risk.entity.RiskCheck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RiskCheckRepository extends JpaRepository<RiskCheck, UUID> {

    Optional<RiskCheck> findByPaymentId(UUID paymentId);

    List<RiskCheck> findTop20ByShopIdOrderByCreatedAtDesc(UUID shopId);
}
