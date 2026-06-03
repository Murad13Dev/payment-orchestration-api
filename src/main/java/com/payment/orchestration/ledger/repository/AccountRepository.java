package com.payment.orchestration.ledger.repository;

import com.payment.orchestration.ledger.entity.Account;
import com.payment.orchestration.ledger.enums.AccountEntityType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    Optional<Account> findByEntityIdAndEntityTypeAndCurrency(
            UUID entityId, AccountEntityType entityType, String currency);
}
