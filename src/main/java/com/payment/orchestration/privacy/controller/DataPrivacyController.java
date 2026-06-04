package com.payment.orchestration.privacy.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.privacy.dto.AnonymizeResponse;
import com.payment.orchestration.privacy.service.DataPrivacyService;
import com.payment.orchestration.retention.dto.RetentionReport;
import com.payment.orchestration.retention.service.DataRetentionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/privacy")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('COMPLIANCE_VIEW')")
@Tag(name = "Data Privacy", description = "PII anonymization and data retention management")
public class DataPrivacyController {

    private final DataPrivacyService   dataPrivacyService;
    private final DataRetentionService dataRetentionService;

    @PostMapping("/payments/{paymentId}/anonymize")
    @Operation(summary = "Anonymize PII fields on a payment (GDPR right to erasure)",
               description = "Replaces customerEmail, customerPhone, customerIp, customerCountry with anonymized values. The payment record itself is preserved for financial audit.")
    public ApiResponse<AnonymizeResponse> anonymizePayment(@PathVariable UUID paymentId) {
        return ApiResponse.success(dataPrivacyService.anonymize(paymentId));
    }

    @PostMapping("/run-retention")
    @Operation(
            summary = "Manually trigger full data retention run",
            description = """
                    Executes all retention tasks in one pass:
                    - Anonymize PII on old payments
                    - Delete expired checkout sessions
                    - Delete expired idempotency keys
                    - Null out raw provider webhook payloads
                    - Null out merchant webhook response bodies
                    - Null out payment attempt raw data
                    Payment records, audit logs and ledger entries are never deleted.
                    """)
    public ApiResponse<RetentionReport> runRetention() {
        return ApiResponse.success(dataRetentionService.runAll(),
                "Data retention completed successfully.");
    }
}
