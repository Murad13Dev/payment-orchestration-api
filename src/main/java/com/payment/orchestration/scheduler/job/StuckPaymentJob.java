package com.payment.orchestration.scheduler.job;

import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.PaymentEventActor;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.payment.service.PaymentStateMachineService;
import com.payment.orchestration.scheduler.service.JobExecutionLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class StuckPaymentJob {

    @Value("${app.scheduler.payment-timeout-minutes:15}")
    private int paymentTimeoutMinutes;

    @Value("${app.scheduler.attempt-timeout-minutes:10}")
    private int attemptTimeoutMinutes;

    private final PaymentRepository         paymentRepository;
    private final PaymentAttemptRepository  attemptRepository;
    private final PaymentStateMachineService stateMachine;
    private final JobExecutionLogger         logger;

    @Scheduled(fixedDelayString = "${app.scheduler.stuck-payment-delay-ms:120000}")
    @Transactional
    public void run() {
        logger.execute("STUCK_PAYMENT_JOB", counter -> {
            LocalDateTime paymentCutoff = LocalDateTime.now().minusMinutes(paymentTimeoutMinutes);
            paymentRepository.findStuckInProgress(paymentCutoff).forEach(payment -> {
                if (stateMachine.canTransition(payment.getStatus(), PaymentStatus.FAILED)) {
                    stateMachine.transition(payment, PaymentStatus.FAILED, PaymentEventActor.SYSTEM,
                            Map.of("reason", "timeout", "timeoutMinutes", paymentTimeoutMinutes));
                    counter.incrementAndGet();
                }
            });

            LocalDateTime attemptCutoff = LocalDateTime.now().minusMinutes(attemptTimeoutMinutes);
            attemptRepository.findStuckProcessing(attemptCutoff).forEach(attempt -> {
                attempt.setStatus(PaymentAttemptStatus.TIMEOUT);
                attempt.setEndedAt(LocalDateTime.now());
                attempt.setErrorMessage("Attempt timed out after " + attemptTimeoutMinutes + " minutes");
                attemptRepository.save(attempt);
                counter.incrementAndGet();
            });
        });
    }
}
