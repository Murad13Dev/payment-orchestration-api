package com.payment.orchestration.webhook.merchant.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.merchant.auth.MerchantSignatureService;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.webhook.merchant.entity.MerchantWebhookEvent;
import com.payment.orchestration.webhook.merchant.enums.MerchantWebhookStatus;
import com.payment.orchestration.webhook.merchant.event.PaymentStatusChangedEvent;
import com.payment.orchestration.notification.service.NotificationService;
import com.payment.orchestration.webhook.merchant.repository.MerchantWebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantWebhookService {

    private static final Set<PaymentStatus> NOTIFIABLE = Set.of(
            PaymentStatus.SUCCEEDED, PaymentStatus.FAILED, PaymentStatus.DECLINED,
            PaymentStatus.CANCELLED, PaymentStatus.REFUNDED, PaymentStatus.PARTIALLY_REFUNDED
    );

    private static final int[]  RETRY_DELAY_MINUTES = {1, 5, 30};

    private final MerchantWebhookEventRepository webhookRepository;
    private final PaymentRepository              paymentRepository;
    private final MerchantSignatureService       signatureService;
    private final EncryptionService              encryptionService;
    private final ObjectMapper                   objectMapper;

    private final NotificationService notificationService;
    private final RestClient restClient = RestClient.create();

    // -------------------------------------------------------------------------
    // Event listener — fires after the DB transaction commits
    // -------------------------------------------------------------------------

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPaymentStatusChanged(PaymentStatusChangedEvent event) {
        if (!NOTIFIABLE.contains(event.newStatus())) return;

        Payment payment = paymentRepository.findById(event.paymentId()).orElse(null);
        if (payment == null) return;

        Shop shop = payment.getShop();
        if (shop.getWebhookUrl() == null || shop.getWebhookUrl().isBlank()) return;

        String payload = buildPayload(payment, event.newStatus());
        MerchantWebhookEvent webhookEvent = webhookRepository.save(MerchantWebhookEvent.builder()
                .paymentId(payment.getId())
                .shopId(shop.getId())
                .eventType("PAYMENT_" + event.newStatus().name())
                .webhookUrl(shop.getWebhookUrl())
                .payload(payload)
                .status(MerchantWebhookStatus.PENDING)
                .build());

        deliver(webhookEvent, shop);
    }

    // -------------------------------------------------------------------------
    // Delivery (used by initial send + background retry job)
    // -------------------------------------------------------------------------

    @Transactional
    public void deliver(MerchantWebhookEvent event, Shop shop) {
        String signingKeyPlain;
        try {
            signingKeyPlain = encryptionService.decrypt(shop.getSigningKey());
        } catch (Exception e) {
            log.error("Cannot decrypt signing key for shop {}", shop.getId());
            markFailed(event, null, null, "Cannot decrypt signing key");
            return;
        }

        String signature = signatureService.sign(signingKeyPlain, event.getPayload());

        try {
            var response = restClient.post()
                    .uri(event.getWebhookUrl())
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .header("X-Signature",  signature)
                    .header("X-Payment-Id", event.getPaymentId().toString())
                    .header("X-Event-Type", event.getEventType())
                    .body(event.getPayload())
                    .retrieve()
                    .toEntity(String.class);

            event.setResponseStatus(response.getStatusCode().value());
            event.setResponseBody(response.getBody());
            event.setAttemptCount(event.getAttemptCount() + 1);
            event.setLastAttemptAt(LocalDateTime.now());
            event.setStatus(MerchantWebhookStatus.SENT);
            event.setNextRetryAt(null);
            webhookRepository.save(event);
            log.info("Merchant webhook delivered: paymentId={} status={}",
                    event.getPaymentId(), response.getStatusCode());

        } catch (Exception e) {
            markFailed(event, null, null, e.getMessage());
        }
    }

    /** Called by background job (EPIC 38) for FAILED events with nextRetryAt <= now */
    @Transactional
    public void retry(UUID webhookEventId) {
        MerchantWebhookEvent event = webhookRepository.findById(webhookEventId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
        Payment payment = paymentRepository.findById(event.getPaymentId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));
        deliver(event, payment.getShop());
    }

    /** Admin manual resend */
    @Transactional
    public void resend(UUID webhookEventId) {
        retry(webhookEventId);
    }

    // -------------------------------------------------------------------------

    private void markFailed(MerchantWebhookEvent event,
                             Integer responseStatus,
                             String responseBody,
                             String error) {
        int attempt = event.getAttemptCount() + 1;
        event.setAttemptCount(attempt);
        event.setLastAttemptAt(LocalDateTime.now());
        event.setResponseStatus(responseStatus);
        event.setResponseBody(responseBody != null ? responseBody : error);

        if (attempt >= event.getMaxAttempts()) {
            event.setStatus(MerchantWebhookStatus.DEAD_LETTER);
            event.setNextRetryAt(null);
            log.warn("Merchant webhook dead-lettered after {} attempts: paymentId={}",
                    attempt, event.getPaymentId());
            notificationService.notifyWebhookDeadLetter(event.getShopId());
        } else {
            int delayMinutes = RETRY_DELAY_MINUTES[Math.min(attempt - 1, RETRY_DELAY_MINUTES.length - 1)];
            event.setStatus(MerchantWebhookStatus.FAILED);
            event.setNextRetryAt(LocalDateTime.now().plusMinutes(delayMinutes));
            log.warn("Merchant webhook delivery failed (attempt {}), retry in {}min: paymentId={}",
                    attempt, delayMinutes, event.getPaymentId());
        }
        webhookRepository.save(event);
    }

    private String buildPayload(Payment payment, PaymentStatus status) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "eventType",       "PAYMENT_" + status.name(),
                    "paymentId",       payment.getId().toString(),
                    "merchantOrderId", payment.getMerchantOrderId(),
                    "status",          status.name(),
                    "amount",          payment.getAmount(),
                    "currency",        payment.getCurrency(),
                    "timestamp",       LocalDateTime.now().toString()
            ));
        } catch (Exception e) {
            throw new RuntimeException("Failed to build webhook payload", e);
        }
    }
}
