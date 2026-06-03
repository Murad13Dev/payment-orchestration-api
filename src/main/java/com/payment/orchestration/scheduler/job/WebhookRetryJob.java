package com.payment.orchestration.scheduler.job;

import com.payment.orchestration.scheduler.service.JobExecutionLogger;
import com.payment.orchestration.webhook.merchant.enums.MerchantWebhookStatus;
import com.payment.orchestration.webhook.merchant.repository.MerchantWebhookEventRepository;
import com.payment.orchestration.webhook.merchant.service.MerchantWebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class WebhookRetryJob {

    private final MerchantWebhookEventRepository webhookRepository;
    private final MerchantWebhookService         webhookService;
    private final JobExecutionLogger             logger;

    @Scheduled(fixedDelayString = "${app.scheduler.webhook-retry-delay-ms:60000}")
    public void run() {
        logger.execute("WEBHOOK_RETRY_JOB", counter -> {
            var retryable = webhookRepository.findRetryable(MerchantWebhookStatus.FAILED, LocalDateTime.now());
            retryable.forEach(event -> {
                try {
                    webhookService.retry(event.getId());
                    counter.incrementAndGet();
                } catch (Exception e) {
                    // Individual failures logged inside retry(); continue to next event
                }
            });
        });
    }
}
