package com.payment.orchestration.operations.controller;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.operations.dto.OperationNoteRequest;
import com.payment.orchestration.operations.dto.RefreshStatusResponse;
import com.payment.orchestration.operations.dto.WebhookEventResponse;
import com.payment.orchestration.operations.service.ManualOperationsService;
import com.payment.orchestration.payment.dto.AdminPaymentResponse;
import com.payment.orchestration.payment.dto.RefundResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import com.payment.orchestration.common.util.PageUtils;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/operations")
@RequiredArgsConstructor
@Tag(name = "Manual Operations", description = "Admin panel for investigating and resolving stuck payments, failed webhooks, and failed refunds")
public class ManualOperationsController {

    private final ManualOperationsService service;

    // ── Stuck Payments ────────────────────────────────────────────────────────

    @GetMapping("/stuck-payments")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    @Operation(
            summary = "List stuck payments",
            description = "Returns IN_PROGRESS payments that have been stale longer than the configured timeout. "
                    + "These payments may need manual force-fail or provider status refresh.")
    public ApiResponse<PageResponse<AdminPaymentResponse>> stuckPayments(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(service.stuckPayments(
                PageUtils.of(page, size, Sort.by("updatedAt").ascending())));
    }

    // ── Failed Webhooks ───────────────────────────────────────────────────────

    @GetMapping("/failed-webhooks")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    @Operation(
            summary = "List failed and dead-lettered webhook events",
            description = "Returns FAILED and DEAD_LETTER webhook delivery attempts. "
                    + "Use POST /admin/webhook-events/{id}/resend to retry individual events.")
    public ApiResponse<PageResponse<WebhookEventResponse>> failedWebhooks(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(service.failedWebhooks(
                PageUtils.of(page, size, Sort.by("createdAt").descending())));
    }

    // ── Failed Refunds ────────────────────────────────────────────────────────

    @GetMapping("/failed-refunds")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    @Operation(
            summary = "List failed and pending refunds",
            description = "Returns refunds in FAILED or PENDING status that require manual review.")
    public ApiResponse<PageResponse<RefundResponse>> failedRefunds(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(service.failedRefunds(
                PageUtils.of(page, size, Sort.by("createdAt").descending())));
    }

    // ── Force Fail ────────────────────────────────────────────────────────────

    @PostMapping("/payments/{id}/force-fail")
    @PreAuthorize("hasAuthority('PAYMENT_MANAGE')")
    @Operation(
            summary = "Force-fail a stuck payment",
            description = "Transitions an IN_PROGRESS or PENDING payment to FAILED. "
                    + "Requires a mandatory note explaining the reason. Action is fully audited. "
                    + "Does NOT affect ledger entries.")
    public ApiResponse<AdminPaymentResponse> forceFail(
            @PathVariable UUID id,
            @Valid @RequestBody OperationNoteRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(
                service.forceFail(id, request.note(), principal),
                "Payment force-failed and audit log recorded.");
    }

    // ── Refresh Status ────────────────────────────────────────────────────────

    @PostMapping("/payments/{id}/refresh-status")
    @PreAuthorize("hasAuthority('PAYMENT_MANAGE')")
    @Operation(
            summary = "Refresh payment status from provider",
            description = "Queries the PSP for the current status of the last payment attempt. "
                    + "If the provider returns SUCCEEDED, the payment is transitioned accordingly. "
                    + "Action is audited. Returns providerQueried=false if provider does not support status queries.")
    public ApiResponse<RefreshStatusResponse> refreshStatus(
            @PathVariable UUID id,
            @Valid @RequestBody OperationNoteRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(service.refreshStatus(id, request.note(), principal));
    }
}
