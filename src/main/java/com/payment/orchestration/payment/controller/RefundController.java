package com.payment.orchestration.payment.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.merchant.auth.MerchantApiPrincipal;
import com.payment.orchestration.payment.dto.CreateRefundRequest;
import com.payment.orchestration.payment.dto.RefundResponse;
import com.payment.orchestration.payment.service.RefundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/payments/{paymentId}/refunds")
@RequiredArgsConstructor
@Tag(name = "Merchant Refunds API", description = "Refund operations for merchants")
public class RefundController {

    private final RefundService refundService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a refund",
               description = "Supports full and partial refunds. Payment must be SUCCEEDED or PARTIALLY_REFUNDED.")
    public ApiResponse<RefundResponse> create(
            @PathVariable UUID paymentId,
            @Valid @RequestBody CreateRefundRequest request,
            @AuthenticationPrincipal MerchantApiPrincipal principal) {
        return ApiResponse.success(refundService.create(paymentId, request, principal));
    }

    @GetMapping
    @Operation(summary = "List refunds for a payment")
    public ApiResponse<List<RefundResponse>> list(
            @PathVariable UUID paymentId,
            @AuthenticationPrincipal MerchantApiPrincipal principal) {
        return ApiResponse.success(refundService.listByPayment(paymentId, principal));
    }
}
