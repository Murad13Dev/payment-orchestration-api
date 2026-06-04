package com.payment.orchestration.scheduler.job;

import com.payment.orchestration.consistency.service.FinancialConsistencyService;
import com.payment.orchestration.scheduler.service.JobExecutionLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Daily financial consistency check.
 * Default: runs at 04:00 (after data retention job at 02:00).
 */
@Component
@RequiredArgsConstructor
public class FinancialConsistencyJob {

    private final FinancialConsistencyService consistencyService;
    private final JobExecutionLogger          logger;

    @Scheduled(cron = "${app.scheduler.consistency-check-cron:0 0 4 * * *}")
    public void run() {
        logger.execute("FINANCIAL_CONSISTENCY_JOB", counter -> {
            var report = consistencyService.runChecks();
            counter.addAndGet(report.getTotalIssues());
        });
    }
}
