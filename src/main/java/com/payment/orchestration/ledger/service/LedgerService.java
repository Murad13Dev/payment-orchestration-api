package com.payment.orchestration.ledger.service;

import com.payment.orchestration.ledger.entity.Account;
import com.payment.orchestration.ledger.entity.Balance;
import com.payment.orchestration.ledger.entity.LedgerEntry;
import com.payment.orchestration.ledger.enums.AccountEntityType;
import com.payment.orchestration.ledger.enums.LedgerEntryType;
import com.payment.orchestration.ledger.enums.LedgerReferenceType;
import com.payment.orchestration.ledger.repository.AccountRepository;
import com.payment.orchestration.ledger.repository.BalanceRepository;
import com.payment.orchestration.ledger.repository.LedgerEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Append-only double-entry ledger.
 *
 * All public methods create immutable LedgerEntry records and atomically
 * update the materialized Balance. No entry is ever modified or deleted.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LedgerService {

    /** Fixed UUID used as the platform entity ID across all currencies. */
    static final UUID PLATFORM_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final AccountRepository     accountRepository;
    private final LedgerEntryRepository entryRepository;
    private final BalanceRepository     balanceRepository;

    // -------------------------------------------------------------------------
    // Domain events
    // -------------------------------------------------------------------------

    /**
     * Payment SUCCEEDED:
     *   SHOP  account +netAmount  (PAYMENT_SUCCEEDED)
     *   PLATFORM account +feeAmount (FEE_CHARGED)
     */
    @Transactional
    public void recordPaymentSucceeded(UUID paymentId, UUID shopId,
                                        String currency, Long grossAmount, Long feeAmount) {
        long net = grossAmount - feeAmount;

        Account shopAccount     = findOrCreate(shopId,      AccountEntityType.SHOP,     currency);
        Account platformAccount = findOrCreate(PLATFORM_ID, AccountEntityType.PLATFORM, currency);

        append(shopAccount,     +net,       LedgerEntryType.PAYMENT_SUCCEEDED, paymentId, LedgerReferenceType.PAYMENT,
               "Payment succeeded — net " + net + " " + currency);
        append(platformAccount, +feeAmount, LedgerEntryType.FEE_CHARGED,       paymentId, LedgerReferenceType.PAYMENT,
               "Fee charged on payment — " + feeAmount + " " + currency);
    }

    /**
     * Refund SUCCEEDED:
     *   SHOP     account -refundAmount   (REFUND_ISSUED)
     *   PLATFORM account -refundFee      (REFUND_FEE_REVERSED) if a fee was charged
     */
    @Transactional
    public void recordRefundIssued(UUID refundId, UUID shopId,
                                    String currency, Long refundAmount, Long refundFee) {
        Account shopAccount     = findOrCreate(shopId,      AccountEntityType.SHOP,     currency);
        Account platformAccount = findOrCreate(PLATFORM_ID, AccountEntityType.PLATFORM, currency);

        append(shopAccount,     -refundAmount, LedgerEntryType.REFUND_ISSUED,       refundId, LedgerReferenceType.REFUND,
               "Refund issued — " + refundAmount + " " + currency);

        if (refundFee != null && refundFee > 0) {
            append(platformAccount, -refundFee, LedgerEntryType.REFUND_FEE_REVERSED, refundId, LedgerReferenceType.REFUND,
                   "Fee reversed on refund — " + refundFee + " " + currency);
        }
    }

    /**
     * Withdrawal SUCCEEDED:
     *   SHOP     account -netAmount        (WITHDRAWAL_PROCESSED)
     *   PLATFORM account +feeAmount        (WITHDRAWAL_FEE_CHARGED)
     */
    @Transactional
    public void recordWithdrawal(UUID withdrawalId, UUID shopId,
                                  String currency, Long grossAmount, Long feeAmount) {
        long net = grossAmount - feeAmount;

        Account shopAccount     = findOrCreate(shopId,      AccountEntityType.SHOP,     currency);
        Account platformAccount = findOrCreate(PLATFORM_ID, AccountEntityType.PLATFORM, currency);

        append(shopAccount,     -net,       LedgerEntryType.WITHDRAWAL_PROCESSED,   withdrawalId, LedgerReferenceType.WITHDRAWAL,
               "Withdrawal processed — net " + net + " " + currency);
        append(platformAccount, +feeAmount, LedgerEntryType.WITHDRAWAL_FEE_CHARGED, withdrawalId, LedgerReferenceType.WITHDRAWAL,
               "Fee charged on withdrawal — " + feeAmount + " " + currency);
    }

    /**
     * Settlement PAID:
     *   SHOP account -settlementAmount (SETTLEMENT_PAID)
     */
    @Transactional
    public void recordSettlementPaid(UUID settlementId, UUID shopId,
                                      String currency, Long amount) {
        Account shopAccount = findOrCreate(shopId, AccountEntityType.SHOP, currency);
        append(shopAccount, -amount, LedgerEntryType.SETTLEMENT_PAID, settlementId, LedgerReferenceType.SETTLEMENT,
               "Settlement paid — " + amount + " " + currency);
    }

    /**
     * Recalculates the materialized balance from all ledger entries.
     * Use for consistency checks or after data migrations.
     */
    @Transactional
    public Long recalculateBalance(UUID accountId) {
        Long computed = entryRepository.sumByAccountId(accountId);
        if (computed == null) computed = 0L;

        Balance balance = balanceRepository.findByAccountId(accountId)
                .orElse(null);
        if (balance != null) {
            long delta = computed - balance.getBalance();
            if (delta > 0) balance.credit(delta);
            else if (delta < 0) balance.debit(-delta);
            balanceRepository.save(balance);
        }
        log.info("Balance recalculated for account {}: {}", accountId, computed);
        return computed;
    }

    // -------------------------------------------------------------------------

    private Account findOrCreate(UUID entityId, AccountEntityType type, String currency) {
        return accountRepository
                .findByEntityIdAndEntityTypeAndCurrency(entityId, type, currency)
                .orElseGet(() -> accountRepository.save(Account.builder()
                        .entityId(entityId)
                        .entityType(type)
                        .currency(currency)
                        .build()));
    }

    private void append(Account account, long amount,
                         LedgerEntryType entryType,
                         UUID referenceId, LedgerReferenceType referenceType,
                         String description) {
        entryRepository.save(LedgerEntry.builder()
                .accountId(account.getId())
                .amount(amount)
                .entryType(entryType)
                .referenceId(referenceId)
                .referenceType(referenceType)
                .description(description)
                .build());

        Balance balance = balanceRepository
                .findByAccountId(account.getId())
                .orElseGet(() -> balanceRepository.save(Balance.builder()
                        .accountId(account.getId())
                        .balance(0L)
                        .build()));

        if (amount >= 0) balance.credit(amount);
        else             balance.debit(-amount);
        balanceRepository.save(balance);
    }
}
