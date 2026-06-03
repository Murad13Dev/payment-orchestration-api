package com.payment.orchestration.payment.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.merchant.auth.MerchantApiPrincipal;
import com.payment.orchestration.payment.dto.CreateWithdrawalRequest;
import com.payment.orchestration.payment.dto.WithdrawalResponse;
import com.payment.orchestration.payment.service.WithdrawalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/withdrawals")
@RequiredArgsConstructor
@Tag(name = "Merchant Withdrawals API", description = "Payout/withdrawal operations for merchants")
public class WithdrawalController {

    private final WithdrawalService withdrawalService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a withdrawal",
               description = "Routes to an available WITHDRAWAL connector and executes immediately")
    public ApiResponse<WithdrawalResponse> create(
            @Valid @RequestBody CreateWithdrawalRequest request,
            @AuthenticationPrincipal MerchantApiPrincipal principal) {
        return ApiResponse.success(withdrawalService.create(request, principal));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get withdrawal by ID")
    public ApiResponse<WithdrawalResponse> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal MerchantApiPrincipal principal) {
        return ApiResponse.success(withdrawalService.getById(id, principal));
    }
}
