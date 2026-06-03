package com.payment.orchestration.auth.security;

import com.payment.orchestration.admin.entity.AdminUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final String PREFIX = "refresh:";

    private final StringRedisTemplate redis;
    private final Duration ttl;

    public RefreshTokenService(StringRedisTemplate redis,
                               @Value("${app.jwt.refresh-token-expiration-ms}") long refreshTtlMs) {
        this.redis = redis;
        this.ttl   = Duration.ofMillis(refreshTtlMs);
    }

    public String create(AdminUser user) {
        String token = UUID.randomUUID().toString();
        redis.opsForValue().set(PREFIX + token, user.getId().toString(), ttl);
        return token;
    }

    public Optional<UUID> getUserId(String token) {
        String value = redis.opsForValue().get(PREFIX + token);
        return Optional.ofNullable(value).map(UUID::fromString);
    }

    public void delete(String token) {
        redis.delete(PREFIX + token);
    }
}
