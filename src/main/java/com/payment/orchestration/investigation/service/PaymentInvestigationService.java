package com.payment.orchestration.investigation.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.fee.enums.FeeReferenceType;
import com.payment.orchestration.fee.repository.PaymentFeeRepository;
import com.payment.orchestration.investigation.dto.PaymentInvestigationResponse;
import com.payment.orchestration.investigation.dto.PaymentInvestigationResponse.*;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.entity.PaymentEvent;
import com.payment.orchestration.payment.entity.Refund;
import com.payment.orchestration.payment.enums.PaymentErrorCode;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.repository.PaymentEventRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.payment.repository.RefundRepository;
import com.payment.orchestration.webhook.merchant.entity.MerchantWebhookEvent;
import com.payment.orchestration.webhook.merchant.repository.MerchantWebhookEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentInvestigationService {

    private final PaymentRepository              paymentRepository;
    private final PaymentAttemptRepository       attemptRepository;
    private final PaymentEventRepository         eventRepository;
    private final RefundRepository               refundRepository;
    private final MerchantWebhookEventRepository webhookRepository;
    private final PaymentFeeRepository           feeRepository;

    @Transactional(readOnly = true)
    public PaymentInvestigationResponse investigate(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));

        boolean canSeeRaw = hasAuthority("PAYMENT_MANAGE");

        var attempts  = attemptRepository.findByPaymentIdOrderByAttemptNumberAsc(paymentId);
        var events    = eventRepository.findByPaymentIdOrderByCreatedAtAsc(paymentId);
        var webhooks  = webhookRepository.findByPaymentIdOrderByCreatedAtDesc(paymentId);
        var refunds   = refundRepository.findByPaymentIdOrderByCreatedAtDesc(paymentId);
        var fees      = feeRepository.findByReferenceIdAndReferenceType(paymentId, FeeReferenceType.PAYMENT);

        return new PaymentInvestigationResponse(
                buildHeader(payment),
                buildCustomer(payment, canSeeRaw),
                buildConnector(payment),
                buildTimeline(events, attempts, webhooks, refunds),
                buildAttempts(attempts, canSeeRaw),
                buildWebhooks(webhooks),
                buildRefunds(refunds),
                buildFees(fees, payment),
                buildSupportInfo(payment)
        );
    }

    // ── Builders ──────────────────────────────────────────────────────────────

    private PaymentHeader buildHeader(Payment p) {
        return new PaymentHeader(
                p.getId(), p.getMerchantOrderId(),
                p.getShop().getId(), p.getShop().getName(),
                p.getAmount(), p.getCurrency(), p.getStatus(),
                p.getType() != null ? p.getType().name() : null,
                p.getPaymentMethod() != null ? p.getPaymentMethod().name() : null,
                p.getRiskDecision(),
                p.getCreatedAt(), p.getUpdatedAt()
        );
    }

    private CustomerInfo buildCustomer(Payment p, boolean canSeeRaw) {
        String ip = p.getCustomerIp();
        if (ip != null && !canSeeRaw) {
            // mask last octet(s) for support view
            int lastDot = ip.lastIndexOf('.');
            ip = lastDot >= 0 ? ip.substring(0, lastDot) + ".***" : "***";
        }
        return new CustomerInfo(p.getCustomerCountry(), ip);
    }

    private ConnectorInfo buildConnector(Payment p) {
        if (p.getSelectedConnector() == null) return null;
        return new ConnectorInfo(
                p.getSelectedConnector().getId(),
                p.getSelectedConnector().getPspTerminal().getProvider().getCode(),
                p.getSelectedTerminal() != null ? p.getSelectedTerminal().getId() : null
        );
    }

    private List<TimelineEntry> buildTimeline(List<PaymentEvent> events,
                                               List<PaymentAttempt> attempts,
                                               List<MerchantWebhookEvent> webhooks,
                                               List<Refund> refunds) {
        List<TimelineEntry> timeline = new ArrayList<>();

        for (PaymentEvent e : events) {
            String desc = e.getOldStatus() != null
                    ? "Status: " + e.getOldStatus() + " → " + e.getNewStatus()
                    : e.getEventType();
            timeline.add(new TimelineEntry(
                    "PAYMENT_EVENT", desc, e.getCreatedAt(),
                    e.getActor() != null ? e.getActor().name() : "SYSTEM"));
        }

        for (PaymentAttempt a : attempts) {
            if (a.getStartedAt() != null) {
                timeline.add(new TimelineEntry(
                        "ATTEMPT_STARTED",
                        "Attempt #" + a.getAttemptNumber() + " started via " + a.getProviderCode(),
                        a.getStartedAt(), "SYSTEM"));
            }
            if (a.getEndedAt() != null) {
                String desc = "Attempt #" + a.getAttemptNumber() + " → " + a.getStatus().name();
                if (a.getNormalizedErrorCode() != null) {
                    desc += " (" + a.getNormalizedErrorCode().name() + ")";
                }
                timeline.add(new TimelineEntry(
                        "ATTEMPT_COMPLETED", desc, a.getEndedAt(), "SYSTEM"));
            }
        }

        for (MerchantWebhookEvent w : webhooks) {
            timeline.add(new TimelineEntry(
                    "WEBHOOK_" + w.getStatus().name(),
                    "Webhook " + w.getEventType() + " → " + w.getStatus().name()
                            + " (attempt " + w.getAttemptCount() + "/" + w.getMaxAttempts() + ")",
                    w.getLastAttemptAt() != null ? w.getLastAttemptAt() : w.getCreatedAt(),
                    "SYSTEM"));
        }

        for (Refund r : refunds) {
            timeline.add(new TimelineEntry(
                    "REFUND_" + r.getStatus().name(),
                    "Refund " + r.getAmount() + " " + r.getCurrency() + " → " + r.getStatus().name(),
                    r.getCreatedAt(), "MERCHANT"));
        }

        timeline.sort(Comparator.comparing(TimelineEntry::timestamp));
        return timeline;
    }

    private List<AttemptSummary> buildAttempts(List<PaymentAttempt> attempts, boolean canSeeRaw) {
        return attempts.stream().map(a -> {
            PaymentErrorCode code = a.getNormalizedErrorCode();
            return new AttemptSummary(
                    a.getId(), a.getAttemptNumber(), a.getProviderCode(),
                    a.getStatus().name(),
                    a.getProviderPaymentRef(),
                    canSeeRaw ? a.getProviderStatus() : null,
                    code != null ? code.name() : null,
                    code != null ? code.customerMessage() : null,
                    canSeeRaw ? a.getErrorCode() : null,
                    canSeeRaw ? a.getErrorMessage() : null,
                    canSeeRaw ? a.getRawResponse() : null,
                    a.getStartedAt(), a.getEndedAt()
            );
        }).toList();
    }

    private List<WebhookSummary> buildWebhooks(List<MerchantWebhookEvent> webhooks) {
        return webhooks.stream().map(w -> new WebhookSummary(
                w.getId(), w.getEventType(), w.getStatus().name(),
                w.getAttemptCount(), w.getMaxAttempts(),
                w.getLastAttemptAt(), w.getNextRetryAt(),
                w.getResponseStatus()
        )).toList();
    }

    private List<RefundSummary> buildRefunds(List<Refund> refunds) {
        return refunds.stream().map(r -> new RefundSummary(
                r.getId(), r.getAmount(), r.getCurrency(),
                r.getStatus().name(), r.getReason(), r.getCreatedAt()
        )).toList();
    }

    private FeeSummary buildFees(List<com.payment.orchestration.fee.entity.PaymentFee> fees,
                                  Payment payment) {
        if (fees.isEmpty()) return null;
        var fee = fees.get(0);
        return new FeeSummary(
                fee.getGrossAmount(), fee.getFeeAmount(), fee.getNetAmount(),
                fee.getFeePercent(), payment.getCurrency()
        );
    }

    private SupportInfo buildSupportInfo(Payment p) {
        return new SupportInfo(
                p.getId().toString(),
                p.getShop().getId().toString(),
                "Search logs with: paymentId=" + p.getId()
        );
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private boolean hasAuthority(String authority) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(authority));
    }
}
