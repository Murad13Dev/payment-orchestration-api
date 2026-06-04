package com.payment.orchestration.provider.adapter.mock;

import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.entity.Withdrawal;
import com.payment.orchestration.payment.entity.WithdrawalAttempt;
import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.PaymentErrorCode;
import com.payment.orchestration.provider.adapter.PaymentProviderAdapter;
import com.payment.orchestration.provider.adapter.ProviderCredentials;
import com.payment.orchestration.provider.adapter.ProviderPaymentResult;
import com.payment.orchestration.provider.adapter.ProviderRefundResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/**
 * Mock adapter for local development and integration testing.
 * Always returns a successful result — no real network calls.
 */
@Component
@RequiredArgsConstructor
public class MockProviderAdapter implements PaymentProviderAdapter {

    private final ObjectMapper objectMapper;

    public static final String CODE = "MOCK";

    @Override
    public String providerCode() {
        return CODE;
    }

    @Override
    public ProviderPaymentResult createPayment(Payment payment,
                                               PaymentAttempt attempt,
                                               ProviderCredentials credentials) {
        return ProviderPaymentResult.builder()
                .success(true)
                .providerPaymentRef("MOCK-" + UUID.randomUUID())
                .providerStatus("SUCCESS")
                .mappedStatus(PaymentAttemptStatus.SUCCEEDED)
                .rawResponse("{\"status\":\"SUCCESS\",\"mock\":true}")
                .build();
    }

    @Override
    public ProviderRefundResult refund(String providerPaymentRef,
                                       Long amount,
                                       String currency,
                                       ProviderCredentials credentials) {
        return ProviderRefundResult.builder()
                .success(true)
                .providerRefundRef("MOCK-REF-" + UUID.randomUUID())
                .providerStatus("REFUNDED")
                .rawResponse("{\"status\":\"REFUNDED\",\"mock\":true}")
                .build();
    }

    @Override
    public boolean verifyWebhook(Map<String, String> headers,
                                 String rawBody,
                                 ProviderCredentials credentials) {
        return true;
    }

    @Override
    public ProviderPaymentResult createWithdrawal(Withdrawal withdrawal,
                                                   WithdrawalAttempt attempt,
                                                   ProviderCredentials credentials) {
        return ProviderPaymentResult.builder()
                .success(true)
                .providerPaymentRef("MOCK-WD-" + UUID.randomUUID())
                .providerStatus("SUCCESS")
                .mappedStatus(PaymentAttemptStatus.SUCCEEDED)
                .rawResponse("{\"status\":\"SUCCESS\",\"mock\":true,\"type\":\"WITHDRAWAL\"}")
                .build();
    }

    /**
     * Mock webhook body format:
     * { "eventId": "evt-123", "providerPaymentRef": "MOCK-uuid", "status": "SUCCESS" }
     */
    @Override
    public String extractEventId(Map<String, String> headers, String rawBody) {
        return parseField(rawBody, "eventId");
    }

    @Override
    public String extractProviderPaymentRef(String rawBody) {
        return parseField(rawBody, "providerPaymentRef");
    }

    @Override
    public String extractProviderStatus(String rawBody) {
        String status = parseField(rawBody, "status");
        return status != null ? status : "SUCCESS";
    }

    private String parseField(String json, String field) {
        try {
            JsonNode node = objectMapper.readTree(json);
            JsonNode value = node.get(field);
            return value != null && !value.isNull() ? value.asText() : null;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public PaymentAttemptStatus mapStatus(String providerStatus) {
        if (providerStatus == null) return PaymentAttemptStatus.ERROR;
        return switch (providerStatus.toUpperCase()) {
            case "SUCCESS", "APPROVED", "CAPTURED"   -> PaymentAttemptStatus.SUCCEEDED;
            case "PENDING", "PROCESSING"             -> PaymentAttemptStatus.PROCESSING;
            case "DECLINED", "REJECTED"              -> PaymentAttemptStatus.DECLINED;
            case "FAILED", "ERROR"                   -> PaymentAttemptStatus.FAILED;
            case "TIMEOUT"                           -> PaymentAttemptStatus.TIMEOUT;
            default                                  -> PaymentAttemptStatus.ERROR;
        };
    }

    @Override
    public ProviderPaymentResult checkPaymentStatus(String providerPaymentRef,
                                                    ProviderCredentials credentials) {
        return ProviderPaymentResult.builder()
                .success(true)
                .providerPaymentRef(providerPaymentRef)
                .providerStatus("SUCCESS")
                .mappedStatus(PaymentAttemptStatus.SUCCEEDED)
                .rawResponse("{\"status\":\"SUCCESS\",\"mock\":true,\"source\":\"status_check\"}")
                .build();
    }

    @Override
    public PaymentErrorCode mapErrorCode(String providerErrorCode) {
        if (providerErrorCode == null) return PaymentErrorCode.UNKNOWN_PROVIDER_ERROR;
        return switch (providerErrorCode.toUpperCase()) {
            case "INSUFFICIENT_FUNDS"                  -> PaymentErrorCode.INSUFFICIENT_FUNDS;
            case "CARD_DECLINED", "HARD_DECLINE"       -> PaymentErrorCode.CARD_DECLINED;
            case "INVALID_CARD", "INVALID_PAN"         -> PaymentErrorCode.INVALID_CARD;
            case "FRAUD", "FRAUD_SUSPECTED"            -> PaymentErrorCode.FRAUD_SUSPECTED;
            case "LIMIT_EXCEEDED", "VELOCITY_EXCEEDED" -> PaymentErrorCode.LIMIT_EXCEEDED;
            case "INVALID_CUSTOMER_DATA"               -> PaymentErrorCode.INVALID_CUSTOMER_DATA;
            case "TIMEOUT"                             -> PaymentErrorCode.PROVIDER_TIMEOUT;
            case "UNAVAILABLE", "SERVICE_DOWN"         -> PaymentErrorCode.PROVIDER_UNAVAILABLE;
            case "ADAPTER_ERROR"                       -> PaymentErrorCode.PROVIDER_UNAVAILABLE;
            default                                    -> PaymentErrorCode.UNKNOWN_PROVIDER_ERROR;
        };
    }
}
