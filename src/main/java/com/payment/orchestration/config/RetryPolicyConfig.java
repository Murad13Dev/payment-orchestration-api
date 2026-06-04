package com.payment.orchestration.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
@RequiredArgsConstructor
public class RetryPolicyConfig {

    private final RetryPolicyProperties retryPolicy;

    /**
     * RestClient used by MerchantWebhookService to deliver webhook callbacks.
     * Configured with connect and read timeouts from app.retry.webhook.*
     */
    @Primary
    @Bean("webhookRestClient")
    public RestClient webhookRestClient() {
        return buildRestClient(
                retryPolicy.getWebhook().getConnectTimeoutSeconds(),
                retryPolicy.getWebhook().getDeliveryTimeoutSeconds()
        );
    }

    /**
     * RestClient intended for PSP/provider HTTP calls.
     * Real provider adapters should inject this instead of creating their own client.
     * Configured from app.retry.provider.*
     */
    @Bean("providerRestClient")
    public RestClient providerRestClient() {
        return buildRestClient(
                retryPolicy.getProvider().getConnectTimeoutSeconds(),
                retryPolicy.getProvider().getReadTimeoutSeconds()
        );
    }

    private RestClient buildRestClient(int connectTimeoutSeconds, int readTimeoutSeconds) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(connectTimeoutSeconds))
                .build();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(readTimeoutSeconds));

        return RestClient.builder()
                .requestFactory(factory)
                .build();
    }
}
