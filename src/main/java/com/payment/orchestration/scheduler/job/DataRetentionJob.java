package com.payment.orchestration.scheduler.job;

import com.payment.orchestration.retention.service.DataRetentionService;
import com.payment.orchestration.scheduler.service.JobExecutionLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Runs daily (default 02:00) and executes all data retention tasks:
 * PII anonymization, session cleanup, idempotency key cleanup,
 * and raw payload archiving across multiple tables.
 */
@Component
@RequiredArgsConstructor
public class DataRetentionJob {

    private final DataRetentionService dataRetentionService;
    private final JobExecutionLogger   logger;

    @Scheduled(cron = "${app.scheduler.retention-cron:0 0 2 * * *}")
    public void run() {
        logger.execute("DATA_RETENTION_JOB", counter -> {
            var report = dataRetentionService.runAll();
            counter.addAndGet(report.total());
        });
    }
}
