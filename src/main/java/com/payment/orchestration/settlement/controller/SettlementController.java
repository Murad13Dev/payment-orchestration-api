package com.payment.orchestration.settlement.controller;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.settlement.dto.GenerateSettlementRequest;
import com.payment.orchestration.settlement.dto.SettlementResponse;
import com.payment.orchestration.settlement.enums.SettlementStatus;
import com.payment.orchestration.settlement.service.SettlementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/settlements")
@RequiredArgsConstructor
@Tag(name = "Settlements", description = "Settlement management for admin")
public class SettlementController {

    private final SettlementService settlementService;

    @PostMapping("/generate")
    @Operation(summary = "Generate a DRAFT settlement for a shop + currency + period")
    public ApiResponse<SettlementResponse> generate(
            @Valid @RequestBody GenerateSettlementRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(settlementService.generate(request, principal.getId()));
    }

    @GetMapping
    @Operation(summary = "List settlements with optional filters")
    public ApiResponse<PageResponse<SettlementResponse>> list(
            @RequestParam(required = false) UUID shopId,
            @RequestParam(required = false) SettlementStatus status,
            @RequestParam(required = false) String currency,
            Pageable pageable) {
        return ApiResponse.success(settlementService.list(shopId, status, currency, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get settlement detail")
    public ApiResponse<SettlementResponse> getById(@PathVariable UUID id) {
        return ApiResponse.success(settlementService.getById(id));
    }

    @PatchMapping("/{id}/confirm")
    @Operation(summary = "Confirm a DRAFT settlement")
    public ApiResponse<SettlementResponse> confirm(@PathVariable UUID id) {
        return ApiResponse.success(settlementService.confirm(id));
    }

    @PatchMapping("/{id}/mark-paid")
    @Operation(summary = "Mark a CONFIRMED settlement as PAID — triggers ledger entry")
    public ApiResponse<SettlementResponse> markPaid(@PathVariable UUID id) {
        return ApiResponse.success(settlementService.markPaid(id));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel a DRAFT or CONFIRMED settlement")
    public ApiResponse<SettlementResponse> cancel(@PathVariable UUID id) {
        return ApiResponse.success(settlementService.cancel(id));
    }

    @GetMapping("/{id}/export")
    @Operation(summary = "Export settlement items as CSV")
    public ResponseEntity<String> export(@PathVariable UUID id) {
        String csv = settlementService.exportCsv(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"settlement-" + id + ".csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
