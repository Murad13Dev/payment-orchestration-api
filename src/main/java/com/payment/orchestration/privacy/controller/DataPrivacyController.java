package com.payment.orchestration.privacy.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.privacy.dto.AnonymizeResponse;
import com.payment.orchestration.privacy.service.DataPrivacyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/privacy")
@RequiredArgsConstructor
@Tag(name = "Data Privacy", description = "PII anonymization and data retention management")
public class DataPrivacyController {

    private final DataPrivacyService dataPrivacyService;

    @PostMapping("/payments/{paymentId}/anonymize")
    @Operation(summary = "Anonymize PII fields on a payment (GDPR right to erasure)",
               description = "Replaces customerEmail, customerPhone, customerIp, customerCountry with anonymized values. The payment record itself is preserved for financial audit.")
    public ApiResponse<AnonymizeResponse> anonymizePayment(@PathVariable UUID paymentId) {
        return ApiResponse.success(dataPrivacyService.anonymize(paymentId));
    }

    @PostMapping("/run-retention")
    @Operation(summary = "Manually trigger data retention job",
               description = "Anonymizes all payments older than the configured retention period (default: 365 days)")
    public ApiResponse<AnonymizeResponse> runRetention() {
        int count = dataPrivacyService.runRetention();
        return ApiResponse.success(AnonymizeResponse.builder()
                .anonymized(true)
                .anonymizedAt(java.time.LocalDateTime.now())
                .message("Anonymized " + count + " payment(s) older than retention period")
                .build());
    }
}
