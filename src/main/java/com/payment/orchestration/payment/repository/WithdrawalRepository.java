package com.payment.orchestration.payment.repository;

import com.payment.orchestration.payment.entity.Withdrawal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WithdrawalRepository extends JpaRepository<Withdrawal, UUID> {

    Optional<Withdrawal> findByShopIdAndMerchantWithdrawalId(UUID shopId, String merchantWithdrawalId);
}
