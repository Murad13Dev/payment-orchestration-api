package com.payment.orchestration.scheduler.job;

import com.payment.orchestration.incident.enums.IncidentType;
import com.payment.orchestration.incident.service.IncidentService;
import com.payment.orchestration.notification.service.NotificationService;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.scheduler.service.JobExecutionLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class HighDeclineRateJob {

    @Value("${app.scheduler.decline-rate-threshold-pct:30.0}")
    private double declineRateThreshold;

    private final PaymentRepository    paymentRepository;
    private final NotificationService  notificationService;
    private final IncidentService      incidentService;
    private final JobExecutionLogger   logger;

    @Scheduled(fixedDelayString = "${app.scheduler.decline-rate-check-ms:900000}")
    public void run() {
        logger.execute("HIGH_DECLINE_RATE_JOB", counter -> {
            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);

            Map<String, Long> byStatus = paymentRepository
                    .countByStatusSince(oneHourAgo)
                    .stream()
                    .collect(Collectors.toMap(
                            row -> ((PaymentStatus) row[0]).name(),
                            row -> (Long) row[1]));

            long total    = byStatus.values().stream().mapToLong(Long::longValue).sum();
            long declined = byStatus.getOrDefault(PaymentStatus.DECLINED.name(), 0L)
                          + byStatus.getOrDefault(PaymentStatus.FAILED.name(), 0L);

            if (total > 0) {
                double rate = (declined * 100.0) / total;
                if (rate >= declineRateThreshold) {
                    notificationService.notifyHighDeclineRate(rate);
                    incidentService.openIfNotActive(
                            IncidentType.FRAUD_SPIKE,
                            String.format("High Decline Rate: %.1f%%", rate),
                            String.format("Payment decline rate reached %.1f%% (threshold: %.1f%%) "
                                    + "in the last hour. See risk dashboard for details.",
                                    rate, declineRateThreshold));
                    counter.incrementAndGet();
                }
            }
        });
    }
}
