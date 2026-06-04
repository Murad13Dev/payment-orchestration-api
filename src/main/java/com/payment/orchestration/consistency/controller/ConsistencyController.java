package com.payment.orchestration.consistency.controller;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.common.util.PageUtils;
import com.payment.orchestration.consistency.dto.ConsistencyReportResponse;
import com.payment.orchestration.consistency.repository.ConsistencyReportRepository;
import com.payment.orchestration.consistency.service.FinancialConsistencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/consistency")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('REPORT_VIEW')")
@Tag(name = "Financial Consistency", description = "Daily checks: SUCCEEDED payments/refunds without ledger entries, duplicate settlements, negative balances, old unsettled payments")
public class ConsistencyController {

    private final ConsistencyReportRepository reportRepository;
    private final FinancialConsistencyService  consistencyService;

    @GetMapping("/reports")
    @Operation(summary = "List consistency check reports (most recent first)")
    public ApiResponse<PageResponse<ConsistencyReportResponse>> list(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(PageResponse.from(
                reportRepository.findAllByOrderByRunAtDesc(
                        PageUtils.of(page, size, Sort.by("runAt").descending()))
                        .map(ConsistencyReportResponse::summary)));
    }

    @GetMapping("/reports/latest")
    @Operation(summary = "Get the latest consistency report with full issue list")
    public ApiResponse<ConsistencyReportResponse> latest() {
        return ApiResponse.success(
                reportRepository.findLatest()
                        .map(ConsistencyReportResponse::from)
                        .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                                "No consistency report found. Run POST /admin/consistency/run first.")));
    }

    @GetMapping("/reports/{id}")
    @Operation(summary = "Get a specific report with full issue list")
    public ApiResponse<ConsistencyReportResponse> getById(@PathVariable UUID id) {
        return ApiResponse.success(
                ConsistencyReportResponse.from(
                        reportRepository.findById(id)
                                .orElseThrow(() -> new BusinessException(
                                        ErrorCode.RESOURCE_NOT_FOUND, "Report not found: " + id))));
    }

    @PostMapping("/run")
    @PreAuthorize("hasAuthority('SETTLEMENT_CONFIRM')")
    @Operation(
            summary = "Manually trigger financial consistency check",
            description = "Runs all 5 checks immediately and returns the report. "
                    + "Normally runs automatically daily at 04:00.")
    public ApiResponse<ConsistencyReportResponse> run() {
        return ApiResponse.success(
                ConsistencyReportResponse.from(consistencyService.runChecks()),
                "Consistency check completed.");
    }
}
