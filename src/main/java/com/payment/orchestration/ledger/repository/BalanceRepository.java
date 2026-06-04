package com.payment.orchestration.ledger.repository;

import com.payment.orchestration.ledger.entity.Balance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BalanceRepository extends JpaRepository<Balance, UUID> {

    Optional<Balance> findByAccountId(UUID accountId);

    @Query("SELECT b FROM Balance b WHERE b.balance < 0")
    List<Balance> findNegativeBalances();
}
