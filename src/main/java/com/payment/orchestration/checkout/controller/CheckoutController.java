package com.payment.orchestration.checkout.controller;

import com.payment.orchestration.checkout.dto.*;
import com.payment.orchestration.checkout.service.CheckoutService;
import com.payment.orchestration.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/checkout")
@RequiredArgsConstructor
@Tag(name = "Public Checkout", description = "Customer-facing checkout endpoints — no authentication required")
public class CheckoutController {

    private final CheckoutService checkoutService;

    @GetMapping("/{token}")
    @Operation(summary = "Load checkout page data",
               description = "Returns shop info, settings, and available payment options for the session")
    public ApiResponse<CheckoutPageResponse> getCheckoutPage(@PathVariable String token) {
        return ApiResponse.success(checkoutService.getCheckoutPage(token));
    }

    @PostMapping("/{token}/pay")
    @Operation(summary = "Submit payment from checkout",
               description = "Triggers routing and cascade execution; returns final payment status")
    public ApiResponse<ProcessCheckoutResponse> processPayment(
            @PathVariable String token,
            @Valid @RequestBody ProcessCheckoutRequest request) {
        return ApiResponse.success(checkoutService.processPayment(token, request));
    }

    @GetMapping("/{token}/status")
    @Operation(summary = "Poll payment status",
               description = "Returns current payment status and redirect URL when in terminal state")
    public ApiResponse<CheckoutStatusResponse> getStatus(@PathVariable String token) {
        return ApiResponse.success(checkoutService.getStatus(token));
    }
}
