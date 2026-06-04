package com.payment.orchestration.release.service;

import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.release.config.FeatureFlagProperties;
import com.payment.orchestration.release.entity.FeatureFlag;
import com.payment.orchestration.release.repository.FeatureFlagRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeatureFlagService {

    private final FeatureFlagProperties  flagProperties;
    private final FeatureFlagRepository  flagRepository;
    private final AuditLogService        auditLogService;

    /**
     * Check if a feature flag is enabled.
     * DB override takes precedence over application.yml default.
     */
    public boolean isEnabled(String flagName) {
        return flagRepository.findByFlagName(flagName)
                .map(FeatureFlag::isEnabled)
                .orElse(flagProperties.isEnabled(flagName));
    }

    /**
     * Returns all flags: config defaults merged with DB overrides.
     * DB overrides shown with their current state.
     */
    public Map<String, FlagState> getAllFlags() {
        Map<String, FlagState> result = new LinkedHashMap<>();

        // Start with config defaults
        flagProperties.getFlags().forEach((name, defaultValue) ->
                result.put(name, new FlagState(name, defaultValue, false, null)));

        // Override with DB values
        flagRepository.findAll().forEach(f ->
                result.put(f.getFlagName(), new FlagState(
                        f.getFlagName(), f.isEnabled(), true, f.getChangedBy())));

        return result;
    }

    @Transactional
    public FlagState toggle(String flagName, boolean enabled, String description, AdminPrincipal actor) {
        FeatureFlag flag = flagRepository.findByFlagName(flagName)
                .orElse(FeatureFlag.builder()
                        .flagName(flagName)
                        .description(description)
                        .build());

        boolean oldValue = flag.isEnabled();
        flag.setEnabled(enabled);
        flag.setChangedBy(actor.getEmail());
        if (description != null) flag.setDescription(description);
        flagRepository.save(flag);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.ADMIN_USER, UUID.fromString("00000000-0000-0000-0000-000000000000"),
                AuditAction.UPDATE,
                "Feature flag '" + flagName + "' changed: " + oldValue + " → " + enabled
                        + " by " + actor.getEmail());

        log.info("Feature flag '{}' {} by {}", flagName, enabled ? "ENABLED" : "DISABLED", actor.getEmail());
        return new FlagState(flagName, enabled, true, actor.getEmail());
    }

    public record FlagState(
            String  name,
            boolean enabled,
            boolean overriddenInDb,
            String  changedBy
    ) {}
}
