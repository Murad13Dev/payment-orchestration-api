package com.payment.orchestration.payment.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.fee.enums.FeeReferenceType;
import com.payment.orchestration.fee.enums.FeeType;
import com.payment.orchestration.fee.service.FeeCalculationService;
import com.payment.orchestration.ledger.service.LedgerService;
import com.payment.orchestration.observability.MetricsService;
import io.micrometer.core.instrument.Timer;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.PaymentErrorCode;
import com.payment.orchestration.payment.enums.PaymentEventActor;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.provider.adapter.mock.MockProviderAdapter;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.provider.adapter.PaymentProviderAdapter;
import com.payment.orchestration.provider.adapter.ProviderAdapterRegistry;
import com.payment.orchestration.provider.adapter.ProviderCredentials;
import com.payment.orchestration.provider.adapter.ProviderPaymentResult;
import com.payment.orchestration.provider.credentials.CredentialEnvironment;
import com.payment.orchestration.provider.credentials.TerminalCredentialsService;
import com.payment.orchestration.routing.RoutingContext;
import com.payment.orchestration.routing.RoutingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CascadeService {

    @Value("${app.provider.environment:SANDBOX}")
    private String providerEnvironmentConfig;

    private final PaymentRepository          paymentRepository;
    private final PaymentAttemptRepository   attemptRepository;
    private final PaymentStateMachineService stateMachine;
    private final RoutingService             routingService;
    private final ProviderAdapterRegistry    adapterRegistry;
    private final TerminalCredentialsService credentialsService;
    private final EncryptionService          encryptionService;
    private final FeeCalculationService      feeCalculationService;
    private final LedgerService              ledgerService;
    private final MetricsService             metricsService;

    /**
     * Executes the cascade payment flow for a PENDING payment.
     *
     * Tries each eligible connector in priority/weight order.
     * Stops on first success or non-retryable decline.
     * Exhausting all connectors results in FAILED.
     */
    @Transactional
    public void execute(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));

        payment = stateMachine.transition(payment, PaymentStatus.IN_PROGRESS, PaymentEventActor.SYSTEM);

        List<ShopConnector> chain;
        try {
            chain = routingService.selectCascadeChain(buildRoutingContext(payment));
        } catch (BusinessException e) {
            log.warn("No connector available for payment {}: {}", paymentId, e.getMessage());
            stateMachine.transition(payment, PaymentStatus.FAILED, PaymentEventActor.SYSTEM);
            return;
        }

        CredentialEnvironment environment = CredentialEnvironment.valueOf(providerEnvironmentConfig);

        for (ShopConnector connector : chain) {
            int attemptNum = attemptRepository.countByPaymentId(paymentId) + 1;
            String providerCode = connector.getPspTerminal().getProvider().getCode();

            PaymentAttempt attempt = attemptRepository.save(PaymentAttempt.builder()
                    .payment(payment)
                    .connector(connector)
                    .terminal(connector.getPspTerminal())
                    .providerCode(providerCode)
                    .attemptNumber(attemptNum)
                    .status(PaymentAttemptStatus.PROCESSING)
                    .startedAt(LocalDateTime.now())
                    .build());

            ProviderCredentials credentials = resolveCredentials(
                    connector.getPspTerminal().getId(), environment);

            ProviderPaymentResult result;
            Timer.Sample timerSample = metricsService.startTimer();
            try {
                // Test mode: route all payments through mock adapter regardless of connector config
                PaymentProviderAdapter adapter = payment.getShop().isTestMode()
                        ? adapterRegistry.get(MockProviderAdapter.CODE)
                        : adapterRegistry.get(providerCode);
                result = adapter.createPayment(payment, attempt, credentials);
                metricsService.stopProviderTimer(timerSample, providerCode, result.success());
            } catch (Exception e) {
                metricsService.stopProviderTimer(timerSample, providerCode, false);
                log.error("Adapter error for connector {} attempt {}: {}",
                        connector.getId(), attemptNum, e.getMessage());
                finaliseAttempt(attempt, PaymentAttemptStatus.ERROR, null, null,
                        "ADAPTER_ERROR", e.getMessage(), PaymentErrorCode.PROVIDER_UNAVAILABLE, null);
                continue; // retryable — try next connector
            }

            PaymentErrorCode normalized = result.normalizedErrorCode() != null
                    ? result.normalizedErrorCode()
                    : (result.success() ? null : PaymentErrorCode.UNKNOWN_PROVIDER_ERROR);

            finaliseAttempt(attempt,
                    result.mappedStatus(),
                    result.providerPaymentRef(),
                    result.providerStatus(),
                    result.errorCode(),
                    result.errorMessage(),
                    normalized,
                    result.rawResponse());

            if (result.success()) {
                payment.setSelectedConnector(connector);
                payment.setSelectedTerminal(connector.getPspTerminal());
                paymentRepository.save(payment);
                stateMachine.transition(payment, PaymentStatus.SUCCEEDED, PaymentEventActor.SYSTEM);
                var fee = feeCalculationService.calculate(
                        payment.getId(), FeeReferenceType.PAYMENT,
                        connector, payment.getAmount(), payment.getCurrency(), FeeType.DP);
                ledgerService.recordPaymentSucceeded(
                        payment.getId(), payment.getShop().getId(),
                        payment.getCurrency(), payment.getAmount(), fee.getFeeAmount());
                log.info("Payment {} succeeded via connector {} attempt {}",
                        paymentId, connector.getId(), attemptNum);
                return;
            }

            if (normalized != null && !normalized.isRetryable()) {
                stateMachine.transition(payment, PaymentStatus.DECLINED, PaymentEventActor.SYSTEM);
                log.info("Payment {} hard-declined by connector {} attempt {} ({})",
                        paymentId, connector.getId(), attemptNum, normalized);
                return;
            }

            log.info("Payment {} attempt {} failed (retryable), trying next connector",
                    paymentId, attemptNum);
        }

        stateMachine.transition(payment, PaymentStatus.FAILED, PaymentEventActor.SYSTEM);
        log.warn("Payment {} exhausted all {} connectors — FAILED", paymentId, chain.size());
    }

    // -------------------------------------------------------------------------

    private RoutingContext buildRoutingContext(Payment payment) {
        String emailPlain = null;
        if (payment.getCustomerEmail() != null) {
            try { emailPlain = encryptionService.decrypt(payment.getCustomerEmail()); }
            catch (Exception ignored) {}
        }
        return RoutingContext.builder()
                .shopId(payment.getShop().getId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .paymentMethod(payment.getPaymentMethod())
                .paymentType(payment.getType())
                .customerEmailPlain(emailPlain)
                .customerCountry(payment.getCustomerCountry())
                .routingGroup(payment.getRoutingGroup())
                .build();
    }

    private ProviderCredentials resolveCredentials(UUID terminalId, CredentialEnvironment env) {
        try {
            return credentialsService.getActiveForAdapter(terminalId, env);
        } catch (BusinessException e) {
            // No credentials configured — pass empty map; mock adapter handles this gracefully
            log.debug("No credentials for terminal {}, using empty config", terminalId);
            return new ProviderCredentials(env.name(), Map.of());
        }
    }

    private void finaliseAttempt(PaymentAttempt attempt,
                                  PaymentAttemptStatus status,
                                  String providerRef,
                                  String providerStatus,
                                  String errorCode,
                                  String errorMessage,
                                  PaymentErrorCode normalizedErrorCode,
                                  String rawResponse) {
        attempt.setStatus(status);
        attempt.setProviderPaymentRef(providerRef);
        attempt.setProviderStatus(providerStatus);
        attempt.setErrorCode(errorCode);
        attempt.setErrorMessage(errorMessage);
        attempt.setNormalizedErrorCode(normalizedErrorCode);
        attempt.setRawResponse(rawResponse);
        attempt.setEndedAt(LocalDateTime.now());
        attemptRepository.save(attempt);
    }
}
