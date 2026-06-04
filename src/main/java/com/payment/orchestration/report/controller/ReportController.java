package com.payment.orchestration.report.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.enums.RefundStatus;
import com.payment.orchestration.reconciliation.dto.ReconciliationItemResponse;
import com.payment.orchestration.report.dto.*;
import com.payment.orchestration.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('REPORT_VIEW')")
@Tag(name = "Admin Reports", description = "Operational reports with optional CSV export")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/payments")
    @Operation(summary = "Payment list report. Add ?format=csv for CSV download.")
    public ResponseEntity<?> payments(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) UUID shopId,
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) String currency,
            @RequestParam(defaultValue = "json") String format,
            Pageable pageable) {

        LocalDateTime dtFrom = from.atStartOfDay();
        LocalDateTime dtTo   = to.atTime(23, 59, 59);
        Page<PaymentReportRow> page = reportService.payments(dtFrom, dtTo, shopId, status, currency, pageable);

        if ("csv".equalsIgnoreCase(format)) {
            List<String[]> rows = page.getContent().stream().map(PaymentReportRow::toCsvRow).toList();
            return csvResponse(reportService.toCsv(PaymentReportRow.csvHeader(), rows), "payments");
        }
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping("/provider-success-rate")
    @Operation(summary = "Provider success rate aggregation")
    public ResponseEntity<?> providerSuccessRate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "json") String format) {

        List<ProviderSuccessRateRow> rows = reportService.providerSuccessRate(
                from.atStartOfDay(), to.atTime(23, 59, 59));

        if ("csv".equalsIgnoreCase(format)) {
            List<String[]> csvRows = rows.stream().map(ProviderSuccessRateRow::toCsvRow).toList();
            return csvResponse(reportService.toCsv(ProviderSuccessRateRow.csvHeader(), csvRows),
                    "provider-success-rate");
        }
        return ResponseEntity.ok(ApiResponse.success(rows));
    }

    @GetMapping("/merchant-volume")
    @Operation(summary = "Merchant volume aggregation by shop + currency")
    public ResponseEntity<?> merchantVolume(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String currency,
            @RequestParam(defaultValue = "json") String format) {

        List<MerchantVolumeRow> rows = reportService.merchantVolume(
                from.atStartOfDay(), to.atTime(23, 59, 59), currency);

        if ("csv".equalsIgnoreCase(format)) {
            List<String[]> csvRows = rows.stream().map(MerchantVolumeRow::toCsvRow).toList();
            return csvResponse(reportService.toCsv(MerchantVolumeRow.csvHeader(), csvRows),
                    "merchant-volume");
        }
        return ResponseEntity.ok(ApiResponse.success(rows));
    }

    @GetMapping("/failed-payments")
    @Operation(summary = "Failed/declined payment report")
    public ResponseEntity<?> failedPayments(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) UUID shopId,
            @RequestParam(defaultValue = "json") String format,
            Pageable pageable) {

        Page<PaymentReportRow> page = reportService.failedPayments(
                from.atStartOfDay(), to.atTime(23, 59, 59), shopId, pageable);

        if ("csv".equalsIgnoreCase(format)) {
            List<String[]> rows = page.getContent().stream().map(PaymentReportRow::toCsvRow).toList();
            return csvResponse(reportService.toCsv(PaymentReportRow.csvHeader(), rows), "failed-payments");
        }
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping("/refunds")
    @Operation(summary = "Refund report")
    public ResponseEntity<?> refunds(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) UUID shopId,
            @RequestParam(required = false) RefundStatus status,
            @RequestParam(defaultValue = "json") String format) {

        List<RefundReportRow> rows = reportService.refunds(
                from.atStartOfDay(), to.atTime(23, 59, 59), shopId, status);

        if ("csv".equalsIgnoreCase(format)) {
            List<String[]> csvRows = rows.stream().map(RefundReportRow::toCsvRow).toList();
            return csvResponse(reportService.toCsv(RefundReportRow.csvHeader(), csvRows), "refunds");
        }
        return ResponseEntity.ok(ApiResponse.success(rows));
    }

    @GetMapping("/reconciliation-mismatches")
    @Operation(summary = "Reconciliation mismatch items for a given import")
    public ApiResponse<Page<ReconciliationItemResponse>> reconciliationMismatches(
            @RequestParam UUID importId,
            Pageable pageable) {
        return ApiResponse.success(reportService.reconciliationMismatches(importId, pageable));
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private ResponseEntity<String> csvResponse(String csv, String fileName) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + ".csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
