package com.payment.orchestration.release.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Default feature flag values from application.yml.
 * DB rows (feature_flags table) override these at runtime without redeployment.
 *
 * Convention:
 * - kebab-case flag names: "new-routing-algorithm", "advanced-risk-scoring"
 * - New risky features default to false until validated
 * - Use "release-<feature>" prefix for release-gated features
 */
@Component
@ConfigurationProperties(prefix = "app.features")
@Getter
@Setter
public class FeatureFlagProperties {

    private Map<String, Boolean> flags = new LinkedHashMap<>();

    public boolean isEnabled(String flagName) {
        return Boolean.TRUE.equals(flags.get(flagName));
    }
}
