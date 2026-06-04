package com.payment.orchestration.webhook.merchant.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.webhook.merchant.service.MerchantWebhookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/webhook-events")
@RequiredArgsConstructor
@Tag(name = "Merchant Webhook Events", description = "Admin management of outgoing merchant webhook deliveries")
public class MerchantWebhookAdminController {

    private final MerchantWebhookService webhookService;

    @PostMapping("/{id}/resend")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    @Operation(summary = "Manually resend a webhook event",
               description = "Re-attempts delivery regardless of current status. Resets attempt counter.")
    public ApiResponse<Void> resend(@PathVariable UUID id) {
        webhookService.resend(id);
        return ApiResponse.success(null);
    }
}
