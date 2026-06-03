package com.payment.orchestration.payment.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.merchant.auth.MerchantApiPrincipal;
import com.payment.orchestration.payment.dto.CreatePaymentRequest;
import com.payment.orchestration.payment.dto.CreatePaymentResponse;
import com.payment.orchestration.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Merchant Payments API", description = "Public payment endpoints for merchants")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new payment",
               description = "Requires X-Api-Key, X-Signature, X-Timestamp, X-Idempotency-Key headers")
    public ApiResponse<CreatePaymentResponse> create(
            @Valid @RequestBody CreatePaymentRequest request,
            @AuthenticationPrincipal MerchantApiPrincipal principal) {

        return ApiResponse.success(paymentService.create(request, principal));
    }
}
