package com.payment.orchestration.operations.service;

import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.operations.dto.RefreshStatusResponse;
import com.payment.orchestration.operations.dto.WebhookEventResponse;
import com.payment.orchestration.payment.dto.AdminPaymentResponse;
import com.payment.orchestration.payment.dto.RefundResponse;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.enums.PaymentEventActor;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.enums.RefundStatus;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.payment.repository.RefundRepository;
import com.payment.orchestration.payment.service.PaymentStateMachineService;
import com.payment.orchestration.provider.adapter.PaymentProviderAdapter;
import com.payment.orchestration.provider.adapter.ProviderAdapterRegistry;
import com.payment.orchestration.provider.adapter.ProviderCredentials;
import com.payment.orchestration.provider.adapter.ProviderPaymentResult;
import com.payment.orchestration.provider.credentials.CredentialEnvironment;
import com.payment.orchestration.provider.credentials.TerminalCredentialsService;
import com.payment.orchestration.webhook.merchant.enums.MerchantWebhookStatus;
import com.payment.orchestration.webhook.merchant.repository.MerchantWebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ManualOperationsService {

    private static final Set<MerchantWebhookStatus> FAILED_WEBHOOK_STATUSES =
            Set.of(MerchantWebhookStatus.FAILED, MerchantWebhookStatus.DEAD_LETTER);

    private static final Set<RefundStatus> PROBLEM_REFUND_STATUSES =
            Set.of(RefundStatus.FAILED, RefundStatus.PENDING);

    @Value("${app.scheduler.payment-timeout-minutes:15}")
    private int paymentTimeoutMinutes;

    @Value("${app.provider.environment:SANDBOX}")
    private String providerEnvironmentConfig;

    private final PaymentRepository              paymentRepository;
    private final PaymentAttemptRepository       attemptRepository;
    private final RefundRepository               refundRepository;
    private final MerchantWebhookEventRepository webhookRepository;
    private final PaymentStateMachineService     stateMachine;
    private final ProviderAdapterRegistry        adapterRegistry;
    private final TerminalCredentialsService     credentialsService;
    private final AuditLogService                auditLogService;

    // ── Stuck Payments ────────────────────────────────────────────────────────

    public PageResponse<AdminPaymentResponse> stuckPayments(Pageable pageable) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(paymentTimeoutMinutes);
        return PageResponse.from(
                paymentRepository.findStuckInProgressPaged(cutoff, pageable)
                        .map(AdminPaymentResponse::from)
        );
    }

    // ── Failed Webhooks ───────────────────────────────────────────────────────

    public PageResponse<WebhookEventResponse> failedWebhooks(Pageable pageable) {
        return PageResponse.from(
                webhookRepository.findByStatusIn(FAILED_WEBHOOK_STATUSES, pageable)
                        .map(WebhookEventResponse::from)
        );
    }

    // ── Failed / Pending Refunds ──────────────────────────────────────────────

    public PageResponse<RefundResponse> failedRefunds(Pageable pageable) {
        return PageResponse.from(
                refundRepository.findByStatusIn(PROBLEM_REFUND_STATUSES, pageable)
                        .map(RefundResponse::from)
        );
    }

    // ── Force-Fail ────────────────────────────────────────────────────────────

    @Transactional
    public AdminPaymentResponse forceFail(UUID paymentId, String note, AdminPrincipal actor) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));

        if (payment.getStatus() != PaymentStatus.IN_PROGRESS
                && payment.getStatus() != PaymentStatus.PENDING) {
            throw new BusinessException(ErrorCode.PAYMENT_INVALID_TRANSITION,
                    "Can only force-fail payments in IN_PROGRESS or PENDING status. Current: "
                            + payment.getStatus());
        }

        stateMachine.transition(payment, PaymentStatus.FAILED, PaymentEventActor.ADMIN,
                Map.of("manual", true, "note", note, "actor", actor.getEmail()));

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.PAYMENT, paymentId,
                AuditAction.STATUS_CHANGED,
                "Manual force-fail by " + actor.getEmail() + ". Note: " + note);

        log.info("Payment {} force-failed by admin {} — note: {}", paymentId, actor.getEmail(), note);

        return AdminPaymentResponse.from(paymentRepository.findById(paymentId).orElseThrow());
    }

    // ── Refresh Status ────────────────────────────────────────────────────────

    @Transactional
    public RefreshStatusResponse refreshStatus(UUID paymentId, String note, AdminPrincipal actor) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));

        var lastAttempt = attemptRepository.findTopByPaymentIdOrderByAttemptNumberDesc(paymentId)
                .orElse(null);

        if (lastAttempt == null || lastAttempt.getProviderPaymentRef() == null) {
            auditLogService.log(actor.getId(), actor.getEmail(),
                    AuditEntityType.PAYMENT, paymentId,
                    AuditAction.UPDATE,
                    "Manual refresh-status attempted — no provider ref found. Note: " + note);

            return new RefreshStatusResponse(paymentId, payment.getStatus(),
                    false, null, "No provider payment reference found for this payment.");
        }

        String providerCode = lastAttempt.getProviderCode();
        PaymentProviderAdapter adapter = adapterRegistry.get(providerCode);

        CredentialEnvironment env = CredentialEnvironment.valueOf(providerEnvironmentConfig);
        ProviderCredentials credentials;
        try {
            credentials = credentialsService.getActiveForAdapter(lastAttempt.getTerminal().getId(), env);
        } catch (BusinessException e) {
            credentials = new ProviderCredentials(env.name(), Map.of());
        }

        ProviderPaymentResult result = adapter.checkPaymentStatus(
                lastAttempt.getProviderPaymentRef(), credentials);

        if (result == null) {
            auditLogService.log(actor.getId(), actor.getEmail(),
                    AuditEntityType.PAYMENT, paymentId,
                    AuditAction.UPDATE,
                    "Manual refresh-status: provider " + providerCode
                            + " does not support status queries. Note: " + note);

            return new RefreshStatusResponse(paymentId, payment.getStatus(),
                    false, null, "Provider " + providerCode + " does not support status queries.");
        }

        String newProviderStatus = result.providerStatus();
        applyStatusRefreshResult(payment, lastAttempt, result, actor, note);

        payment = paymentRepository.findById(paymentId).orElseThrow();
        return new RefreshStatusResponse(paymentId, payment.getStatus(),
                true, newProviderStatus,
                "Provider status refreshed: " + newProviderStatus);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void applyStatusRefreshResult(Payment payment, PaymentAttempt attempt,
                                           ProviderPaymentResult result,
                                           AdminPrincipal actor, String note) {
        attempt.setProviderStatus(result.providerStatus());
        if (result.rawResponse() != null) attempt.setRawResponse(result.rawResponse());
        attemptRepository.save(attempt);

        if (result.success() && payment.getStatus() == PaymentStatus.IN_PROGRESS) {
            payment.setSelectedConnector(attempt.getConnector());
            payment.setSelectedTerminal(attempt.getTerminal());
            paymentRepository.save(payment);
            stateMachine.transition(payment, PaymentStatus.SUCCEEDED, PaymentEventActor.ADMIN,
                    Map.of("manual", true, "source", "refresh_status",
                            "note", note, "actor", actor.getEmail()));
        }

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.PAYMENT, payment.getId(),
                AuditAction.UPDATE,
                "Manual refresh-status: provider=" + attempt.getProviderCode()
                        + " result=" + result.providerStatus()
                        + ". Note: " + note);
    }
}
