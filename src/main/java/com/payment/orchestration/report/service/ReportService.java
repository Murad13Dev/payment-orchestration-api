package com.payment.orchestration.report.service;

import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.enums.RefundStatus;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.payment.repository.RefundRepository;
import com.payment.orchestration.reconciliation.enums.MatchStatus;
import com.payment.orchestration.reconciliation.repository.ReconciliationItemRepository;
import com.payment.orchestration.report.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final PaymentRepository        paymentRepository;
    private final PaymentAttemptRepository attemptRepository;
    private final RefundRepository         refundRepository;
    private final ReconciliationItemRepository reconItemRepository;

    @Transactional(readOnly = true)
    public Page<PaymentReportRow> payments(LocalDateTime from, LocalDateTime to,
                                            UUID shopId, PaymentStatus status,
                                            String currency, Pageable pageable) {
        return paymentRepository
                .findForReport(from, to, shopId, status, currency, pageable)
                .map(PaymentReportRow::from);
    }

    @Transactional(readOnly = true)
    public List<ProviderSuccessRateRow> providerSuccessRate(LocalDateTime from, LocalDateTime to) {
        var attempts = attemptRepository.findAll().stream()
                .filter(a -> a.getCreatedAt() != null
                        && !a.getCreatedAt().isBefore(from)
                        && !a.getCreatedAt().isAfter(to))
                .collect(Collectors.groupingBy(
                        a -> a.getProviderCode() != null ? a.getProviderCode() : "UNKNOWN"));

        List<ProviderSuccessRateRow> rows = new ArrayList<>();
        attempts.forEach((code, list) -> {
            long total     = list.size();
            long succeeded = list.stream().filter(a -> a.getStatus() == PaymentAttemptStatus.SUCCEEDED).count();
            long failed    = list.stream().filter(a -> a.getStatus() == PaymentAttemptStatus.FAILED
                                                    || a.getStatus() == PaymentAttemptStatus.ERROR).count();
            long declined  = list.stream().filter(a -> a.getStatus() == PaymentAttemptStatus.DECLINED).count();
            double rate    = total > 0 ? (succeeded * 100.0 / total) : 0.0;
            rows.add(new ProviderSuccessRateRow(code, total, succeeded, failed, declined, rate));
        });
        rows.sort(Comparator.comparingLong(ProviderSuccessRateRow::getTotalAttempts).reversed());
        return rows;
    }

    @Transactional(readOnly = true)
    public List<MerchantVolumeRow> merchantVolume(LocalDateTime from, LocalDateTime to, String currency) {
        var payments = paymentRepository.findAll().stream()
                .filter(p -> p.getCreatedAt() != null
                        && !p.getCreatedAt().isBefore(from)
                        && !p.getCreatedAt().isAfter(to)
                        && (currency == null || currency.equalsIgnoreCase(p.getCurrency())))
                .collect(Collectors.groupingBy(
                        p -> p.getShop().getId() + ":" + p.getCurrency()));

        List<MerchantVolumeRow> rows = new ArrayList<>();
        payments.forEach((key, list) -> {
            var shop           = list.get(0).getShop();
            var cur            = list.get(0).getCurrency();
            long count         = list.size();
            long succeeded     = list.stream().filter(p -> p.getStatus() == PaymentStatus.SUCCEEDED).count();
            long totalAmount   = list.stream().filter(p -> p.getStatus() == PaymentStatus.SUCCEEDED)
                                              .mapToLong(p -> p.getAmount()).sum();
            double rate        = count > 0 ? (succeeded * 100.0 / count) : 0.0;
            rows.add(new MerchantVolumeRow(shop.getId(), shop.getName(), cur, count, succeeded, totalAmount, rate));
        });
        rows.sort(Comparator.comparingLong(MerchantVolumeRow::getTotalSucceededAmount).reversed());
        return rows;
    }

    @Transactional(readOnly = true)
    public Page<PaymentReportRow> failedPayments(LocalDateTime from, LocalDateTime to,
                                                  UUID shopId, Pageable pageable) {
        return paymentRepository
                .findForReport(from, to, shopId, PaymentStatus.FAILED, null, pageable)
                .map(PaymentReportRow::from);
    }

    @Transactional(readOnly = true)
    public List<RefundReportRow> refunds(LocalDateTime from, LocalDateTime to,
                                          UUID shopId, RefundStatus status) {
        return refundRepository.findForReport(from, to, shopId, status)
                .stream().map(RefundReportRow::from).toList();
    }

    @Transactional(readOnly = true)
    public Page<com.payment.orchestration.reconciliation.dto.ReconciliationItemResponse>
    reconciliationMismatches(UUID importId, Pageable pageable) {
        return reconItemRepository.findMismatches(importId, pageable)
                .map(com.payment.orchestration.reconciliation.dto.ReconciliationItemResponse::from);
    }

    // ── CSV serialisation ──────────────────────────────────────────────────

    public String toCsv(String[] header, List<String[]> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append(csvLine(header));
        rows.forEach(row -> sb.append(csvLine(row)));
        return sb.toString();
    }

    private String csvLine(String[] cols) {
        return Arrays.stream(cols)
                .map(s -> s == null ? "" : "\"" + s.replace("\"", "\"\"") + "\"")
                .collect(Collectors.joining(",")) + "\n";
    }
}
