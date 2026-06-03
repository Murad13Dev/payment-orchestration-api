package com.payment.orchestration.scheduler.job;

import com.payment.orchestration.payment.enums.CheckoutSessionStatus;
import com.payment.orchestration.payment.repository.CheckoutSessionRepository;
import com.payment.orchestration.scheduler.service.JobExecutionLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ExpiredSessionJob {

    private final CheckoutSessionRepository sessionRepository;
    private final JobExecutionLogger        logger;

    @Scheduled(fixedDelayString = "${app.scheduler.expired-session-delay-ms:60000}")
    @Transactional
    public void run() {
        logger.execute("EXPIRED_SESSION_JOB", counter -> {
            var expired = sessionRepository.findExpired(LocalDateTime.now());
            expired.forEach(session -> {
                session.setStatus(CheckoutSessionStatus.EXPIRED);
                sessionRepository.save(session);
                counter.incrementAndGet();
            });
        });
    }
}
