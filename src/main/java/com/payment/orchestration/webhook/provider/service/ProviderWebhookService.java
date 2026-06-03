package com.payment.orchestration.webhook.provider.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.PaymentEventActor;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.service.PaymentStateMachineService;
import com.payment.orchestration.provider.adapter.PaymentProviderAdapter;
import com.payment.orchestration.provider.adapter.ProviderAdapterRegistry;
import com.payment.orchestration.provider.adapter.ProviderCredentials;
import com.payment.orchestration.provider.credentials.CredentialEnvironment;
import com.payment.orchestration.provider.credentials.TerminalCredentialsService;
import com.payment.orchestration.webhook.provider.entity.ProviderWebhookEvent;
import com.payment.orchestration.webhook.provider.enums.ProviderWebhookStatus;
import com.payment.orchestration.webhook.provider.repository.ProviderWebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProviderWebhookService {

    @Value("${app.provider.environment:SANDBOX}")
    private String providerEnvironmentConfig;

    private final ProviderWebhookEventRepository webhookRepository;
    private final ProviderAdapterRegistry        adapterRegistry;
    private final PaymentAttemptRepository       attemptRepository;
    private final PaymentStateMachineService     stateMachine;
    private final TerminalCredentialsService     credentialsService;
    private final ObjectMapper                   objectMapper;

    @Transactional
    public void receive(String providerCode, Map<String, String> headers, String rawBody) {

        PaymentProviderAdapter adapter;
        try {
            adapter = adapterRegistry.get(providerCode);
        } catch (BusinessException e) {
            log.warn("Webhook received for unknown provider code: {}", providerCode);
            return;
        }

        String eventId = adapter.extractEventId(headers, rawBody);

        // Idempotency check
        if (eventId != null) {
            boolean exists = webhookRepository
                    .findByProviderCodeAndProviderEventId(providerCode, eventId)
                    .isPresent();
            if (exists) {
                log.debug("Duplicate webhook ignored: provider={} eventId={}", providerCode, eventId);
                return;
            }
        }

        ProviderWebhookEvent event = webhookRepository.save(ProviderWebhookEvent.builder()
                .providerCode(providerCode)
                .providerEventId(eventId)
                .rawHeaders(serializeHeaders(headers))
                .rawBody(rawBody)
                .status(ProviderWebhookStatus.RECEIVED)
                .build());

        processEvent(event, adapter, headers, rawBody);
    }

    // -------------------------------------------------------------------------

    private void processEvent(ProviderWebhookEvent event,
                              PaymentProviderAdapter adapter,
                              Map<String, String> headers,
                              String rawBody) {
        event.setStatus(ProviderWebhookStatus.PROCESSING);
        webhookRepository.save(event);

        try {
            String providerPaymentRef = adapter.extractProviderPaymentRef(rawBody);
            if (providerPaymentRef == null) {
                throw new RuntimeException("Could not extract providerPaymentRef from webhook body");
            }

            String providerStatus = adapter.extractProviderStatus(rawBody);

            PaymentAttempt attempt = attemptRepository
                    .findByProviderPaymentRefWithPayment(providerPaymentRef)
                    .orElseThrow(() -> new RuntimeException(
                            "No attempt found for providerPaymentRef: " + providerPaymentRef));

            event.setPaymentAttemptId(attempt.getId());
            event.setPaymentId(attempt.getPayment().getId());

            verifySignature(adapter, headers, rawBody, attempt);

            PaymentAttemptStatus mappedStatus = adapter.mapStatus(providerStatus);
            attempt.setStatus(mappedStatus);
            attempt.setProviderStatus(providerStatus);
            if (attempt.getEndedAt() == null) {
                attempt.setEndedAt(LocalDateTime.now());
            }
            attemptRepository.save(attempt);

            updatePaymentStatus(attempt, mappedStatus);

            event.setStatus(ProviderWebhookStatus.PROCESSED);
            event.setProcessedAt(LocalDateTime.now());
            log.info("Provider webhook processed: provider={} ref={} status={}",
                    event.getProviderCode(), providerPaymentRef, providerStatus);

        } catch (Exception e) {
            event.setStatus(ProviderWebhookStatus.FAILED);
            event.setProcessingError(e.getMessage());
            log.error("Provider webhook processing failed: provider={} error={}",
                    event.getProviderCode(), e.getMessage());
        } finally {
            webhookRepository.save(event);
        }
    }

    private void verifySignature(PaymentProviderAdapter adapter,
                                  Map<String, String> headers,
                                  String rawBody,
                                  PaymentAttempt attempt) {
        CredentialEnvironment env = CredentialEnvironment.valueOf(providerEnvironmentConfig);
        ProviderCredentials credentials;
        try {
            credentials = credentialsService.getActiveForAdapter(attempt.getTerminal().getId(), env);
        } catch (BusinessException e) {
            log.debug("No credentials for terminal {} — skipping signature verification",
                    attempt.getTerminal().getId());
            return;
        }
        if (!adapter.verifyWebhook(headers, rawBody, credentials)) {
            throw new RuntimeException("Webhook signature verification failed");
        }
    }

    private void updatePaymentStatus(PaymentAttempt attempt, PaymentAttemptStatus attemptStatus) {
        PaymentStatus newStatus = switch (attemptStatus) {
            case SUCCEEDED   -> PaymentStatus.SUCCEEDED;
            case DECLINED    -> PaymentStatus.DECLINED;
            case FAILED, ERROR, TIMEOUT -> PaymentStatus.FAILED;
            default          -> null;
        };

        if (newStatus == null) return;

        var payment = attempt.getPayment();
        if (stateMachine.canTransition(payment.getStatus(), newStatus)) {
            stateMachine.transition(payment, newStatus, PaymentEventActor.PROVIDER);
        }
    }

    private String serializeHeaders(Map<String, String> headers) {
        try {
            return objectMapper.writeValueAsString(headers);
        } catch (Exception e) {
            return "{}";
        }
    }
}
