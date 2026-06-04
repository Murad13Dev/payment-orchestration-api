package com.payment.orchestration.investigation.dto;

import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.enums.PaymentErrorCode;
import com.payment.orchestration.risk.enums.RiskDecision;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Unified investigation view for support staff.
 * Sensitive provider internals are masked unless the caller has PAYMENT_MANAGE authority.
 */
public record PaymentInvestigationResponse(

        PaymentHeader          payment,
        CustomerInfo           customer,
        ConnectorInfo          connector,
        List<TimelineEntry>    timeline,
        List<AttemptSummary>   attempts,
        List<WebhookSummary>   webhooks,
        List<RefundSummary>    refunds,
        FeeSummary             fees,
        SupportInfo            support

) {

    // ── Nested records ────────────────────────────────────────────────────────

    public record PaymentHeader(
            UUID          id,
            String        merchantOrderId,
            UUID          shopId,
            String        shopName,
            Long          amount,
            String        currency,
            PaymentStatus status,
            String        type,
            String        paymentMethod,
            RiskDecision  riskDecision,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    public record CustomerInfo(
            String customerCountry,
            String customerIp         // masked for SUPPORT: "x.x.x.***"
    ) {}

    public record ConnectorInfo(
            UUID   connectorId,
            String providerCode,
            UUID   terminalId
    ) {}

    public record TimelineEntry(
            String        type,
            String        description,
            LocalDateTime timestamp,
            String        actor
    ) {}

    public record AttemptSummary(
            UUID              id,
            int               attemptNumber,
            String            providerCode,
            String            status,
            String            providerPaymentRef,
            String            providerStatus,      // null for SUPPORT_ADMIN
            String            normalizedErrorCode, // always visible — safe
            String            customerMessage,     // always visible — safe
            String            errorCode,           // raw — null for SUPPORT_ADMIN
            String            errorMessage,        // raw — null for SUPPORT_ADMIN
            String            rawResponse,         // null for SUPPORT_ADMIN
            LocalDateTime     startedAt,
            LocalDateTime     endedAt
    ) {}

    public record WebhookSummary(
            UUID          id,
            String        eventType,
            String        status,
            int           attemptCount,
            int           maxAttempts,
            LocalDateTime lastAttemptAt,
            LocalDateTime nextRetryAt,
            Integer       responseStatus
    ) {}

    public record RefundSummary(
            UUID          id,
            Long          amount,
            String        currency,
            String        status,
            String        reason,
            LocalDateTime createdAt
    ) {}

    public record FeeSummary(
            Long       grossAmount,
            Long       feeAmount,
            Long       netAmount,
            BigDecimal feePercent,
            String     currency
    ) {}

    public record SupportInfo(
            String paymentIdCopyable,
            String shopIdCopyable,
            String logCorrelationHint
    ) {}
}
