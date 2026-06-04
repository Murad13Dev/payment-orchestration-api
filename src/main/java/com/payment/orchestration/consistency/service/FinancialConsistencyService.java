package com.payment.orchestration.consistency.service;

import com.payment.orchestration.consistency.entity.ConsistencyIssue;
import com.payment.orchestration.consistency.entity.ConsistencyReport;
import com.payment.orchestration.consistency.enums.ConsistencyIssueSeverity;
import com.payment.orchestration.consistency.enums.ConsistencyIssueType;
import com.payment.orchestration.consistency.repository.ConsistencyReportRepository;
import com.payment.orchestration.ledger.entity.Balance;
import com.payment.orchestration.ledger.repository.BalanceRepository;
import com.payment.orchestration.ledger.repository.LedgerEntryRepository;
import com.payment.orchestration.notification.service.NotificationService;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.settlement.repository.SettlementItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinancialConsistencyService {

    private static final int MAX_ISSUES_PER_CHECK = 100;

    @Value("${app.consistency.unsettled-days-threshold:30}")
    private int unsettledDaysThreshold;

    private final ConsistencyReportRepository reportRepository;
    private final LedgerEntryRepository       ledgerEntryRepository;
    private final BalanceRepository           balanceRepository;
    private final PaymentRepository           paymentRepository;
    private final SettlementItemRepository    settlementItemRepository;
    private final NotificationService         notificationService;

    @Transactional
    public ConsistencyReport runChecks() {
        long start = System.currentTimeMillis();
        LocalDateTime runAt = LocalDateTime.now();
        List<ConsistencyIssue> issues = new ArrayList<>();

        check1_paymentsWithoutLedger(issues);
        check2_refundsWithoutLedger(issues);
        check3_paymentsInMultipleSettlements(issues);
        check4_negativeBalances(issues);
        check5_oldUnsettledPayments(issues);

        long durationMs = System.currentTimeMillis() - start;
        int critical = (int) issues.stream().filter(i -> i.getSeverity() == ConsistencyIssueSeverity.CRITICAL).count();
        int warning  = (int) issues.stream().filter(i -> i.getSeverity() == ConsistencyIssueSeverity.WARNING).count();
        int info     = (int) issues.stream().filter(i -> i.getSeverity() == ConsistencyIssueSeverity.INFO).count();

        ConsistencyReport report = ConsistencyReport.builder()
                .runAt(runAt)
                .durationMs(durationMs)
                .status(issues.isEmpty() ? "CLEAN" : "ISSUES_FOUND")
                .totalIssues(issues.size())
                .criticalCount(critical)
                .warningCount(warning)
                .infoCount(info)
                .build();

        reportRepository.save(report);

        issues.forEach(i -> i.setReport(report));
        report.getIssues().addAll(issues);
        reportRepository.save(report);

        log.info("Financial consistency check completed: {} issues ({} critical, {} warning) in {}ms",
                issues.size(), critical, warning, durationMs);

        if (critical > 0) {
            notificationService.notifyFinancialConsistencyMismatch(critical, issues.size());
        }

        return report;
    }

    // ── Check 1: SUCCEEDED payment without ledger entry ──────────────────────

    private void check1_paymentsWithoutLedger(List<ConsistencyIssue> issues) {
        List<UUID> ids = ledgerEntryRepository.findPaymentsWithoutLedgerEntry(MAX_ISSUES_PER_CHECK);
        for (UUID id : ids) {
            issues.add(issue(ConsistencyIssueType.PAYMENT_WITHOUT_LEDGER_ENTRY,
                    ConsistencyIssueSeverity.CRITICAL,
                    id.toString(), "PAYMENT",
                    "SUCCEEDED payment has no PAYMENT_SUCCEEDED ledger entry. "
                            + "Financial records may be incomplete. paymentId=" + id));
        }
        if (!ids.isEmpty()) log.warn("Check 1 — {} payments without ledger entry", ids.size());
    }

    // ── Check 2: SUCCEEDED refund without ledger entry ───────────────────────

    private void check2_refundsWithoutLedger(List<ConsistencyIssue> issues) {
        List<UUID> ids = ledgerEntryRepository.findRefundsWithoutLedgerEntry(MAX_ISSUES_PER_CHECK);
        for (UUID id : ids) {
            issues.add(issue(ConsistencyIssueType.REFUND_WITHOUT_LEDGER_ENTRY,
                    ConsistencyIssueSeverity.CRITICAL,
                    id.toString(), "REFUND",
                    "SUCCEEDED refund has no REFUND_ISSUED ledger entry. "
                            + "Balance may be incorrect. refundId=" + id));
        }
        if (!ids.isEmpty()) log.warn("Check 2 — {} refunds without ledger entry", ids.size());
    }

    // ── Check 3: Payment in multiple settlements ──────────────────────────────

    private void check3_paymentsInMultipleSettlements(List<ConsistencyIssue> issues) {
        List<UUID> ids = settlementItemRepository.findPaymentsInMultipleSettlements(MAX_ISSUES_PER_CHECK);
        for (UUID id : ids) {
            issues.add(issue(ConsistencyIssueType.PAYMENT_IN_MULTIPLE_SETTLEMENTS,
                    ConsistencyIssueSeverity.CRITICAL,
                    id.toString(), "PAYMENT",
                    "Payment appears in more than one settlement. "
                            + "Merchant may have been over-settled. paymentId=" + id));
        }
        if (!ids.isEmpty()) log.warn("Check 3 — {} payments in multiple settlements", ids.size());
    }

    // ── Check 4: Negative balance ─────────────────────────────────────────────

    private void check4_negativeBalances(List<ConsistencyIssue> issues) {
        List<Balance> negatives = balanceRepository.findNegativeBalances();
        for (Balance b : negatives) {
            issues.add(issue(ConsistencyIssueType.NEGATIVE_BALANCE,
                    ConsistencyIssueSeverity.CRITICAL,
                    b.getAccountId().toString(), "ACCOUNT",
                    "Account has negative balance: " + b.getBalance()
                            + ". This should never occur in normal operations. accountId=" + b.getAccountId()));
        }
        if (!negatives.isEmpty()) log.warn("Check 4 — {} negative balances", negatives.size());
    }

    // ── Check 5: Old unsettled SUCCEEDED payments ─────────────────────────────

    private void check5_oldUnsettledPayments(List<ConsistencyIssue> issues) {
        List<UUID> ids = paymentRepository.findOldUnsettledPayments(
                unsettledDaysThreshold, MAX_ISSUES_PER_CHECK);
        for (UUID id : ids) {
            issues.add(issue(ConsistencyIssueType.OLD_UNSETTLED_PAYMENT,
                    ConsistencyIssueSeverity.WARNING,
                    id.toString(), "PAYMENT",
                    "SUCCEEDED payment older than " + unsettledDaysThreshold
                            + " days has no settlement item. "
                            + "May have been missed in settlement generation. paymentId=" + id));
        }
        if (!ids.isEmpty()) log.warn("Check 5 — {} old unsettled payments", ids.size());
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private ConsistencyIssue issue(ConsistencyIssueType type, ConsistencyIssueSeverity severity,
                                    String entityId, String entityType, String description) {
        return ConsistencyIssue.builder()
                .issueType(type)
                .severity(severity)
                .entityId(entityId)
                .entityType(entityType)
                .description(description)
                .build();
    }
}
