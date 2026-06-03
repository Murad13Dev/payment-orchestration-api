package com.payment.orchestration.webhook.provider.controller;

import com.payment.orchestration.webhook.provider.service.ProviderWebhookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/webhooks/provider")
@RequiredArgsConstructor
@Tag(name = "Provider Webhooks", description = "Receive payment status callbacks from PSP providers")
public class ProviderWebhookController {

    private final ProviderWebhookService webhookService;

    @PostMapping("/{providerCode}")
    @Operation(summary = "Receive provider webhook",
               description = "Raw body is stored and processed idempotently. Always returns 200 to prevent provider retries on processing errors.")
    public ResponseEntity<Void> receive(
            @PathVariable String providerCode,
            @RequestHeader Map<String, String> headers,
            @RequestBody String rawBody) {

        webhookService.receive(providerCode, headers, rawBody);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
