package com.payment.orchestration.risk.service;

import com.payment.orchestration.risk.entity.VelocityLimit;
import com.payment.orchestration.risk.enums.RiskDecision;
import com.payment.orchestration.risk.enums.VelocityDimension;
import com.payment.orchestration.risk.repository.VelocityLimitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VelocityService {

    private static final String KEY_PREFIX = "risk:velocity:";

    private final StringRedisTemplate         redis;
    private final VelocityLimitRepository     velocityLimitRepository;

    /**
     * Increments counter for (dimension, value, shopId) and checks against active limits.
     * Returns the most severe risk decision triggered, or ALLOW if no limits breached.
     */
    public RiskDecision check(UUID shopId, VelocityDimension dimension, String value) {
        if (value == null || value.isBlank()) return RiskDecision.ALLOW;

        List<VelocityLimit> limits = velocityLimitRepository.findActive(dimension, shopId);
        if (limits.isEmpty()) return RiskDecision.ALLOW;

        RiskDecision result = RiskDecision.ALLOW;

        for (VelocityLimit limit : limits) {
            String key = KEY_PREFIX + dimension.name().toLowerCase()
                       + ":" + (shopId != null ? shopId : "global")
                       + ":" + value.toLowerCase();

            Long count = redis.opsForValue()
                    .increment(key);

            if (count == 1) {
                // First hit — set TTL
                redis.expire(key, Duration.ofMinutes(limit.getWindowMinutes()));
            }

            if (count != null && count > limit.getMaxAttempts()) {
                result = result.max(limit.getRiskDecision());
            }
        }

        return result;
    }
}
