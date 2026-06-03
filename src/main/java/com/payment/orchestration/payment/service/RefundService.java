package com.payment.orchestration.payment.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.merchant.auth.MerchantApiPrincipal;
import com.payment.orchestration.payment.dto.CreateRefundRequest;
import com.payment.orchestration.payment.dto.RefundResponse;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.entity.Refund;
import com.payment.orchestration.payment.entity.RefundAttempt;
import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.PaymentEventActor;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.enums.RefundAttemptStatus;
import com.payment.orchestration.payment.enums.RefundStatus;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.payment.repository.RefundAttemptRepository;
import com.payment.orchestration.payment.repository.RefundRepository;
import com.payment.orchestration.ledger.service.LedgerService;
import com.payment.orchestration.provider.adapter.PaymentProviderAdapter;
import com.payment.orchestration.provider.adapter.ProviderAdapterRegistry;
import com.payment.orchestration.provider.adapter.ProviderCredentials;
import com.payment.orchestration.provider.adapter.ProviderRefundResult;
import com.payment.orchestration.provider.credentials.CredentialEnvironment;
import com.payment.orchestration.provider.credentials.TerminalCredentialsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefundService {

    private static final Set<PaymentStatus> REFUNDABLE = Set.of(
            PaymentStatus.SUCCEEDED, PaymentStatus.PARTIALLY_REFUNDED
    );

    @Value("${app.provider.environment:SANDBOX}")
    private String providerEnvironmentConfig;

    private final PaymentRepository          paymentRepository;
    private final RefundRepository           refundRepository;
    private final RefundAttemptRepository    refundAttemptRepository;
    private final PaymentAttemptRepository   paymentAttemptRepository;
    private final PaymentStateMachineService stateMachine;
    private final ProviderAdapterRegistry    adapterRegistry;
    private final TerminalCredentialsService credentialsService;
    private final LedgerService              ledgerService;

    @Transactional
    public RefundResponse create(UUID paymentId,
                                 CreateRefundRequest request,
                                 MerchantApiPrincipal principal) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));

        if (!payment.getShop().getId().equals(principal.getShopId())) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_FOUND);
        }

        if (!REFUNDABLE.contains(payment.getStatus())) {
            throw new BusinessException(ErrorCode.PAYMENT_INVALID_TRANSITION,
                    "Payment status " + payment.getStatus() + " is not refundable");
        }

        long alreadyRefunded = refundRepository.sumSucceededByPaymentId(paymentId);
        long remaining = payment.getAmount() - alreadyRefunded;
        if (request.getAmount() > remaining) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "Refund amount " + request.getAmount() +
                    " exceeds remaining refundable amount " + remaining);
        }

        Refund refund = refundRepository.save(Refund.builder()
                .payment(payment)
                .amount(request.getAmount())
                .currency(payment.getCurrency())
                .status(RefundStatus.PENDING)
                .reason(request.getReason())
                .build());

        var succeededAttempts = paymentAttemptRepository.findSucceededByPaymentId(paymentId);
        if (succeededAttempts.isEmpty()) {
            refund.setStatus(RefundStatus.FAILED);
            refundRepository.save(refund);
            throw new BusinessException(ErrorCode.PAYMENT_NOT_FOUND,
                    "No succeeded payment attempt found for refund");
        }
        var originalAttempt = succeededAttempts.get(0);
        String providerCode = originalAttempt.getProviderCode();

        CredentialEnvironment env = CredentialEnvironment.valueOf(providerEnvironmentConfig);
        ProviderCredentials credentials;
        try {
            credentials = credentialsService.getActiveForAdapter(originalAttempt.getTerminal().getId(), env);
        } catch (BusinessException e) {
            credentials = new ProviderCredentials(env.name(), Map.of());
        }

        RefundAttempt attempt = refundAttemptRepository.save(RefundAttempt.builder()
                .refund(refund)
                .connector(originalAttempt.getConnector())
                .terminal(originalAttempt.getTerminal())
                .providerCode(providerCode)
                .status(RefundAttemptStatus.PROCESSING)
                .startedAt(LocalDateTime.now())
                .build());

        ProviderRefundResult result;
        try {
            PaymentProviderAdapter adapter = adapterRegistry.get(providerCode);
            result = adapter.refund(
                    originalAttempt.getProviderPaymentRef(),
                    request.getAmount(),
                    payment.getCurrency(),
                    credentials
            );
        } catch (Exception e) {
            log.error("Refund adapter error for payment {}: {}", paymentId, e.getMessage());
            finaliseAttempt(attempt, RefundAttemptStatus.ERROR, null, null, "ADAPTER_ERROR", e.getMessage(), null);
            refund.setStatus(RefundStatus.FAILED);
            refundRepository.save(refund);
            return RefundResponse.from(refund);
        }

        finaliseAttempt(attempt,
                result.success() ? RefundAttemptStatus.SUCCEEDED : RefundAttemptStatus.FAILED,
                result.providerRefundRef(),
                result.providerStatus(),
                result.errorCode(),
                result.errorMessage(),
                result.rawResponse());

        if (result.success()) {
            refund.setStatus(RefundStatus.SUCCEEDED);
            refundRepository.save(refund);
            ledgerService.recordRefundIssued(
                    refund.getId(), payment.getShop().getId(),
                    payment.getCurrency(), request.getAmount(), 0L);

            long newTotal = alreadyRefunded + request.getAmount();
            PaymentStatus newPaymentStatus = newTotal >= payment.getAmount()
                    ? PaymentStatus.REFUNDED
                    : PaymentStatus.PARTIALLY_REFUNDED;

            stateMachine.transition(payment, newPaymentStatus, PaymentEventActor.MERCHANT);
            log.info("Refund {} succeeded for payment {} — new status: {}", refund.getId(), paymentId, newPaymentStatus);
        } else {
            refund.setStatus(RefundStatus.FAILED);
            refundRepository.save(refund);
            log.warn("Refund {} failed for payment {}: {}", refund.getId(), paymentId, result.errorMessage());
        }

        return RefundResponse.from(refund);
    }

    @Transactional(readOnly = true)
    public java.util.List<RefundResponse> listByPayment(UUID paymentId, MerchantApiPrincipal principal) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));
        if (!payment.getShop().getId().equals(principal.getShopId())) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_FOUND);
        }
        return refundRepository.findByPaymentIdOrderByCreatedAtDesc(paymentId)
                .stream().map(RefundResponse::from).toList();
    }

    private void finaliseAttempt(RefundAttempt attempt,
                                  RefundAttemptStatus status,
                                  String providerRef,
                                  String providerStatus,
                                  String errorCode,
                                  String errorMessage,
                                  String rawResponse) {
        attempt.setStatus(status);
        attempt.setProviderRefundRef(providerRef);
        attempt.setProviderStatus(providerStatus);
        attempt.setErrorCode(errorCode);
        attempt.setErrorMessage(errorMessage);
        attempt.setRawResponse(rawResponse);
        attempt.setEndedAt(LocalDateTime.now());
        refundAttemptRepository.save(attempt);
    }
}
