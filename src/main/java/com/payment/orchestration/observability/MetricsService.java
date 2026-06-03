package com.payment.orchestration.observability;

import com.payment.orchestration.payment.enums.PaymentStatus;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final MeterRegistry meterRegistry;

    // ── Payment counters ───────────────────────────────────────────────────

    public void recordPaymentCreated(String currency) {
        counter("payment.created", "currency", currency).increment();
    }

    public void recordPaymentStatusChange(PaymentStatus status, String currency) {
        counter("payment.status.change", "status", status.name(), "currency", currency).increment();
    }

    // ── Provider response time ─────────────────────────────────────────────

    public Timer.Sample startTimer() {
        return Timer.start(meterRegistry);
    }

    public void stopProviderTimer(Timer.Sample sample, String providerCode, boolean success) {
        sample.stop(Timer.builder("provider.response.time")
                .tag("provider", providerCode)
                .tag("success", String.valueOf(success))
                .register(meterRegistry));
    }

    // ── Webhook counters ───────────────────────────────────────────────────

    public void recordWebhookDelivered() {
        counter("webhook.merchant.delivered").increment();
    }

    public void recordWebhookFailed() {
        counter("webhook.merchant.failed").increment();
    }

    public void recordWebhookDeadLetter() {
        counter("webhook.merchant.dead_letter").increment();
    }

    // ── Risk counters ──────────────────────────────────────────────────────

    public void recordRiskBlock() {
        counter("risk.payment.blocked").increment();
    }

    // ── helpers ────────────────────────────────────────────────────────────

    private Counter counter(String name, String... tags) {
        Counter.Builder builder = Counter.builder(name);
        for (int i = 0; i + 1 < tags.length; i += 2) {
            builder.tag(tags[i], tags[i + 1]);
        }
        return builder.register(meterRegistry);
    }
}
