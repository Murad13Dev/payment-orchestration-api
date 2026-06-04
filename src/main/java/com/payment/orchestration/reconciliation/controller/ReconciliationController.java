package com.payment.orchestration.reconciliation.controller;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.reconciliation.dto.ReconciliationImportResponse;
import com.payment.orchestration.reconciliation.dto.ReconciliationItemResponse;
import com.payment.orchestration.reconciliation.enums.MatchStatus;
import com.payment.orchestration.reconciliation.enums.ReviewStatus;
import com.payment.orchestration.reconciliation.service.ReconciliationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/admin/reconciliation")
@RequiredArgsConstructor
@Tag(name = "Reconciliation", description = "Provider file upload and transaction matching")
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    @PostMapping("/upload")
    @PreAuthorize("hasAuthority('SETTLEMENT_CONFIRM')")
    @Operation(summary = "Upload provider reconciliation CSV file",
               description = "CSV format: provider_ref,amount,currency,status (header required)")
    public ApiResponse<ReconciliationImportResponse> upload(
            @RequestParam("providerCode") String providerCode,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(
                reconciliationService.upload(providerCode, file, periodFrom, periodTo, principal.getId()));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SETTLEMENT_VIEW')")
    @Operation(summary = "List all reconciliation imports")
    public ApiResponse<PageResponse<ReconciliationImportResponse>> list(Pageable pageable) {
        return ApiResponse.success(reconciliationService.listImports(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SETTLEMENT_VIEW')")
    @Operation(summary = "Get reconciliation import detail")
    public ApiResponse<ReconciliationImportResponse> getById(@PathVariable UUID id) {
        return ApiResponse.success(reconciliationService.getById(id));
    }

    @GetMapping("/{id}/items")
    @PreAuthorize("hasAuthority('SETTLEMENT_VIEW')")
    @Operation(summary = "List reconciliation items with optional match status filter")
    public ApiResponse<PageResponse<ReconciliationItemResponse>> listItems(
            @PathVariable UUID id,
            @RequestParam(required = false) MatchStatus matchStatus,
            Pageable pageable) {
        return ApiResponse.success(reconciliationService.listItems(id, matchStatus, pageable));
    }

    @PatchMapping("/items/{itemId}/review")
    @PreAuthorize("hasAuthority('SETTLEMENT_CONFIRM')")
    @Operation(summary = "Mark a reconciliation item as REVIEWED or IGNORED")
    public ApiResponse<ReconciliationItemResponse> review(
            @PathVariable UUID itemId,
            @RequestParam ReviewStatus reviewStatus,
            @RequestParam(required = false) String notes) {
        return ApiResponse.success(reconciliationService.reviewItem(itemId, reviewStatus, notes));
    }
}
