package com.payment.orchestration.investigation.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.investigation.dto.PaymentInvestigationResponse;
import com.payment.orchestration.investigation.service.PaymentInvestigationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/admin/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Investigation", description = "Unified support view: timeline, attempts, webhooks, refunds and fees in a single call")
public class PaymentInvestigationController {

    private final PaymentInvestigationService service;

    @GetMapping("/{id}/investigation")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    @Operation(
            summary = "Full investigation view for a payment",
            description = """
                    Returns a complete picture of a payment for support staff investigation:
                    - Chronological timeline merging status changes, attempts, webhooks and refunds
                    - Attempt details with provider status and error codes
                    - Webhook delivery history
                    - Refund history
                    - Fee summary
                    - Copyable IDs and log correlation hint

                    Provider raw data (rawResponse, errorMessage) is masked for roles without
                    PAYMENT_MANAGE permission (e.g. SUPPORT_ADMIN). Normalized error codes
                    and customer-safe messages are always visible.
                    """)
    public ApiResponse<PaymentInvestigationResponse> investigate(@PathVariable UUID id) {
        return ApiResponse.success(service.investigate(id));
    }
}
