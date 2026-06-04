package com.payment.orchestration.merchant.onboarding.controller;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.merchant.dto.MerchantResponse;
import com.payment.orchestration.merchant.onboarding.dto.IntegrationGuide;
import com.payment.orchestration.merchant.onboarding.dto.UpdateOnboardingRequest;
import com.payment.orchestration.merchant.onboarding.dto.WebhookValidationResult;
import com.payment.orchestration.merchant.onboarding.service.MerchantOnboardingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/merchants/{merchantId}")
@RequiredArgsConstructor
@Tag(name = "Merchant Onboarding", description = "Track merchant onboarding progress from DRAFT to LIVE")
public class MerchantOnboardingController {

    private final MerchantOnboardingService onboardingService;

    @PatchMapping("/onboarding")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    @Operation(
            summary = "Update merchant onboarding status and technical contacts",
            description = "Set status (DRAFT→CONFIGURED→TESTING→READY_FOR_PRODUCTION) and technical contact details.")
    public ApiResponse<MerchantResponse> updateOnboarding(
            @PathVariable UUID merchantId,
            @Valid @RequestBody UpdateOnboardingRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(onboardingService.updateOnboarding(merchantId, request, principal));
    }

    @PostMapping("/validate-webhook")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    @Operation(
            summary = "Send a test ping to the merchant's webhook URL",
            description = "Attempts to reach the webhook URL with X-Test-Ping: true. "
                    + "Records webhookValidatedAt on success. Required before go-live.")
    public ApiResponse<WebhookValidationResult> validateWebhook(
            @PathVariable UUID merchantId,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(onboardingService.validateWebhook(merchantId, principal));
    }

    @PostMapping("/shops/{shopId}/test-mode")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    @Operation(
            summary = "Enable or disable test mode on a shop",
            description = "When testMode=true, all payments from this shop are routed to the mock adapter. "
                    + "Disable before go-live — go-live action disables it automatically.")
    public ApiResponse<MerchantResponse> setTestMode(
            @PathVariable UUID merchantId,
            @PathVariable UUID shopId,
            @RequestParam boolean enabled,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(onboardingService.setTestMode(shopId, enabled, principal));
    }

    @PostMapping("/go-live")
    @PreAuthorize("hasAuthority('MERCHANT_CREATE')")
    @Operation(
            summary = "Activate merchant for live payment processing",
            description = """
                    Validates readiness and sets merchant status to LIVE:
                    - At least one active shop
                    - At least one shop has a webhook URL
                    - Webhook URL has been validated (webhookValidatedAt set)
                    - At least one active API key exists
                    - Disables test mode on all shops
                    Action is audited.
                    """)
    public ApiResponse<MerchantResponse> goLive(
            @PathVariable UUID merchantId,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(
                onboardingService.goLive(merchantId, principal),
                "Merchant is now LIVE. Test mode disabled on all shops.");
    }

    @GetMapping("/integration-guide")
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    @Operation(
            summary = "Get merchant integration guide",
            description = "Returns step-by-step integration instructions, sample API requests, "
                    + "and webhook verification code samples for the merchant's technical team.")
    public ApiResponse<IntegrationGuide> integrationGuide(@PathVariable UUID merchantId) {
        return ApiResponse.success(onboardingService.integrationGuide(merchantId));
    }
}
