package com.payment.orchestration.payment.repository;

import com.payment.orchestration.payment.entity.WithdrawalAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WithdrawalAttemptRepository extends JpaRepository<WithdrawalAttempt, UUID> {

    List<WithdrawalAttempt> findByWithdrawalIdOrderByAttemptNumberAsc(UUID withdrawalId);

    int countByWithdrawalId(UUID withdrawalId);
}
