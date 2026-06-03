package com.payment.orchestration.provider.adapter;

import java.util.Map;

/**
 * Generic credential holder passed to every provider adapter.
 * Each adapter interprets the config map according to its own schema.
 */
public record ProviderCredentials(
        String              environment,  // SANDBOX or PRODUCTION
        Map<String, String> config        // provider-specific key/value pairs
) {}
