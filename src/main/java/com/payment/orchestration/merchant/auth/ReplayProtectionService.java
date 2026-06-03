package com.payment.orchestration.merchant.auth;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class ReplayProtectionService {

    private static final Duration TTL = Duration.ofMinutes(10);
    private static final String KEY_PREFIX = "merchant:replay:";

    private final StringRedisTemplate redis;

    public ReplayProtectionService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    /**
     * Returns true if this (apiKeyId, timestamp) pair has been seen before — replay detected.
     * First call for a new pair marks it as seen and returns false.
     */
    public boolean isReplay(UUID apiKeyId, String timestamp) {
        String key = KEY_PREFIX + apiKeyId + ":" + timestamp;
        Boolean isNew = redis.opsForValue().setIfAbsent(key, "1", TTL);
        return Boolean.FALSE.equals(isNew);
    }
}
