package com.payment.orchestration.provider.onboarding.controller;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.provider.dto.ProviderResponse;
import com.payment.orchestration.provider.onboarding.dto.ChecklistItemResponse;
import com.payment.orchestration.provider.onboarding.dto.ChecklistSummaryResponse;
import com.payment.orchestration.provider.onboarding.dto.UpdateChecklistItemRequest;
import com.payment.orchestration.provider.onboarding.enums.ProviderChecklistItem;
import com.payment.orchestration.provider.onboarding.service.ProviderOnboardingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/providers/{providerId}/checklist")
@RequiredArgsConstructor
@Tag(name = "Provider Onboarding", description = "Track provider onboarding progress and validate production readiness")
public class ProviderChecklistController {

    private final ProviderOnboardingService onboardingService;

    @GetMapping
    @PreAuthorize("hasAuthority('PROVIDER_VIEW')")
    @Operation(
            summary = "Get provider checklist summary",
            description = "Returns all checklist items with status, blockers list, and production readiness flag. "
                    + "readyForProduction=true means all REQUIRED items are PASSED or NA.")
    public ApiResponse<ChecklistSummaryResponse> summary(@PathVariable UUID providerId) {
        return ApiResponse.success(onboardingService.getSummary(providerId));
    }

    @PatchMapping("/{item}")
    @PreAuthorize("hasAuthority('PROVIDER_UPDATE')")
    @Operation(
            summary = "Update a checklist item",
            description = "Mark an item as PASSED, FAILED, or NA. Add notes to document what was tested.")
    public ApiResponse<ChecklistItemResponse> updateItem(
            @PathVariable UUID providerId,
            @PathVariable ProviderChecklistItem item,
            @Valid @RequestBody UpdateChecklistItemRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(onboardingService.updateItem(providerId, item, request, principal));
    }

    @PostMapping("/go-live")
    @PreAuthorize("hasAuthority('PROVIDER_CREATE')")
    @Operation(
            summary = "Activate provider for production",
            description = "Validates that all REQUIRED checklist items are PASSED or NA, then sets provider status to ACTIVE. "
                    + "Blocked if any required item is NOT_CHECKED or FAILED. Action is audited.")
    public ApiResponse<ProviderResponse> goLive(
            @PathVariable UUID providerId,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(
                onboardingService.goLive(providerId, principal),
                "Provider activated for production. All required checklist items confirmed.");
    }
}
