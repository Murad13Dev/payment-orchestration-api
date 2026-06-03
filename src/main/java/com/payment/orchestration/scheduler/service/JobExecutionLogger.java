package com.payment.orchestration.scheduler.service;

import com.payment.orchestration.scheduler.entity.JobExecutionLog;
import com.payment.orchestration.scheduler.enums.JobStatus;
import com.payment.orchestration.scheduler.repository.JobExecutionLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobExecutionLogger {

    private final JobExecutionLogRepository logRepository;

    /**
     * Wraps a job execution with DB logging.
     * The counter AtomicInteger can be incremented by the task to track processed items.
     */
    public void execute(String jobName, JobTask task) {
        JobExecutionLog entry = logRepository.save(JobExecutionLog.builder()
                .jobName(jobName)
                .status(JobStatus.RUNNING)
                .build());

        AtomicInteger counter = new AtomicInteger(0);
        try {
            task.run(counter);
            entry.setStatus(JobStatus.SUCCESS);
            entry.setItemsProcessed(counter.get());
            log.info("Job [{}] completed: {} items processed", jobName, counter.get());
        } catch (Exception e) {
            entry.setStatus(JobStatus.FAILED);
            entry.setItemsProcessed(counter.get());
            entry.setErrorMessage(e.getMessage());
            log.error("Job [{}] failed after {} items: {}", jobName, counter.get(), e.getMessage());
        } finally {
            entry.setEndedAt(LocalDateTime.now());
            logRepository.save(entry);
        }
    }

    @FunctionalInterface
    public interface JobTask {
        void run(AtomicInteger counter) throws Exception;
    }
}
