package com.payment.orchestration.scheduler.job;

import com.payment.orchestration.privacy.service.DataPrivacyService;
import com.payment.orchestration.scheduler.service.JobExecutionLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Runs daily and anonymizes PII for payments older than the retention period.
 * Default: runs at 02:00 every day.
 */
@Component
@RequiredArgsConstructor
public class DataRetentionJob {

    private final DataPrivacyService dataPrivacyService;
    private final JobExecutionLogger logger;

    @Scheduled(cron = "${app.scheduler.retention-cron:0 0 2 * * *}")
    public void run() {
        logger.execute("DATA_RETENTION_JOB", counter -> {
            int anonymized = dataPrivacyService.runRetention();
            counter.addAndGet(anonymized);
        });
    }
}
