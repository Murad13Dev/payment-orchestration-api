package com.payment.orchestration.payment.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.entity.PaymentEvent;
import com.payment.orchestration.payment.enums.PaymentEventActor;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.PaymentEventRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.observability.MetricsService;
import com.payment.orchestration.webhook.merchant.event.PaymentStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PaymentStateMachineService {

    private static final Map<PaymentStatus, Set<PaymentStatus>> ALLOWED_TRANSITIONS;

    static {
        ALLOWED_TRANSITIONS = new EnumMap<>(PaymentStatus.class);
        ALLOWED_TRANSITIONS.put(PaymentStatus.CREATED,              Set.of(PaymentStatus.PENDING,     PaymentStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(PaymentStatus.PENDING,              Set.of(PaymentStatus.IN_PROGRESS, PaymentStatus.CANCELLED,  PaymentStatus.EXPIRED));
        ALLOWED_TRANSITIONS.put(PaymentStatus.IN_PROGRESS,          Set.of(PaymentStatus.AUTHORIZED,  PaymentStatus.SUCCEEDED,  PaymentStatus.FAILED,
                                                                            PaymentStatus.DECLINED,    PaymentStatus.CANCELLED,  PaymentStatus.EXPIRED));
        ALLOWED_TRANSITIONS.put(PaymentStatus.AUTHORIZED,           Set.of(PaymentStatus.SUCCEEDED,   PaymentStatus.CANCELLED,  PaymentStatus.FAILED));
        ALLOWED_TRANSITIONS.put(PaymentStatus.SUCCEEDED,            Set.of(PaymentStatus.REFUNDED,    PaymentStatus.PARTIALLY_REFUNDED));
        ALLOWED_TRANSITIONS.put(PaymentStatus.PARTIALLY_REFUNDED,   Set.of(PaymentStatus.REFUNDED));
        // Terminal states: FAILED, DECLINED, CANCELLED, EXPIRED, REFUNDED → no transitions
    }

    private final PaymentRepository        paymentRepository;
    private final PaymentEventRepository   eventRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final MetricsService           metricsService;

    /**
     * Validates and applies a status transition.
     * Atomically updates payment.status and appends a PaymentEvent.
     */
    @Transactional
    public Payment transition(Payment payment,
                              PaymentStatus newStatus,
                              PaymentEventActor actor) {
        return transition(payment, newStatus, actor, null);
    }

    @Transactional
    public Payment transition(Payment payment,
                              PaymentStatus newStatus,
                              PaymentEventActor actor,
                              Map<String, Object> metadata) {

        PaymentStatus currentStatus = payment.getStatus();

        Set<PaymentStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of());
        if (!allowed.contains(newStatus)) {
            throw new BusinessException(
                    ErrorCode.PAYMENT_INVALID_TRANSITION,
                    "Cannot transition from " + currentStatus + " to " + newStatus
            );
        }

        eventRepository.save(PaymentEvent.builder()
                .payment(payment)
                .eventType("STATUS_CHANGED")
                .oldStatus(currentStatus)
                .newStatus(newStatus)
                .actor(actor)
                .metadata(metadata)
                .build());

        payment.setStatus(newStatus);
        Payment saved = paymentRepository.save(payment);
        metricsService.recordPaymentStatusChange(newStatus, saved.getCurrency());
        eventPublisher.publishEvent(new PaymentStatusChangedEvent(saved.getId(), currentStatus, newStatus));
        return saved;
    }

    /**
     * Returns true if the transition is valid without throwing or side effects.
     */
    public boolean canTransition(PaymentStatus from, PaymentStatus to) {
        return ALLOWED_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }

    /**
     * Returns true if the status has no outgoing transitions (terminal state).
     */
    public boolean isTerminal(PaymentStatus status) {
        return ALLOWED_TRANSITIONS.getOrDefault(status, Set.of()).isEmpty();
    }
}
