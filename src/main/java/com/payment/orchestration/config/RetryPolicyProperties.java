package com.payment.orchestration.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "app.retry")
@Getter
@Setter
public class RetryPolicyProperties {

    private WebhookPolicy webhook = new WebhookPolicy();
    private ProviderPolicy provider = new ProviderPolicy();

    @Getter
    @Setter
    public static class WebhookPolicy {
        /** Delay between retry attempts in minutes. Length also determines max attempts. */
        private List<Integer> retryDelaysMinutes = List.of(1, 5, 15, 60, 360);
        /** Maximum number of delivery attempts before dead-lettering. */
        private int maxAttempts = 5;
        /** HTTP read timeout for webhook delivery calls, in seconds. */
        private int deliveryTimeoutSeconds = 10;
        /** HTTP connect timeout for webhook delivery calls, in seconds. */
        private int connectTimeoutSeconds = 5;
    }

    @Getter
    @Setter
    public static class ProviderPolicy {
        /** HTTP connect timeout when calling a PSP, in seconds. */
        private int connectTimeoutSeconds = 5;
        /** HTTP read timeout when calling a PSP, in seconds. */
        private int readTimeoutSeconds = 10;
    }
}
