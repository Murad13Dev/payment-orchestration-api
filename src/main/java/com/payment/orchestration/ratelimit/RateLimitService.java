package com.payment.orchestration.ratelimit;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RateLimitService {

    private static final String KEY_PREFIX = "rate:";

    private final StringRedisTemplate redis;

    /**
     * Sliding fixed-window counter.
     *
     * @param bucketKey    unique key (e.g. "login:1.2.3.4", "merchant:pk_xxx")
     * @param maxRequests  allowed requests per window
     * @param windowSeconds window duration in seconds
     * @return RateLimitResult with allowed flag + remaining TTL
     */
    public RateLimitResult check(String bucketKey, int maxRequests, int windowSeconds) {
        String key = KEY_PREFIX + bucketKey;
        Long count = redis.opsForValue().increment(key);

        if (count == null) count = 1L;

        if (count == 1) {
            redis.expire(key, Duration.ofSeconds(windowSeconds));
        }

        long ttl = redis.getExpire(key, TimeUnit.SECONDS);
        boolean allowed = count <= maxRequests;
        return new RateLimitResult(allowed, count, maxRequests, ttl > 0 ? ttl : windowSeconds);
    }

    public record RateLimitResult(boolean allowed, long count, int limit, long retryAfterSeconds) {}
}
