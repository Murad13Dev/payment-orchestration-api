package com.payment.orchestration.auth.security;

import com.payment.orchestration.admin.entity.AdminUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private static final String CLAIM_PURPOSE = "purpose";
    private static final String CLAIM_ROLE    = "role";
    private static final String CLAIM_EMAIL   = "email";
    private static final String PURPOSE_ACCESS       = "access";
    private static final String PURPOSE_2FA_PENDING  = "2fa_pending";
    private static final long   TEMP_TOKEN_TTL_MS    = 5 * 60 * 1000L; // 5 min

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.access-token-expiration-ms}")
    private long accessTokenExpirationMs;

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(AdminUser user) {
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim(CLAIM_PURPOSE, PURPOSE_ACCESS)
                .claim(CLAIM_ROLE, user.getRole().name())
                .claim(CLAIM_EMAIL, user.getEmail())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessTokenExpirationMs))
                .signWith(signingKey())
                .compact();
    }

    public String generateTempToken(UUID userId) {
        return Jwts.builder()
                .subject(userId.toString())
                .claim(CLAIM_PURPOSE, PURPOSE_2FA_PENDING)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + TEMP_TOKEN_TTL_MS))
                .signWith(signingKey())
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isAccessToken(String token) {
        return PURPOSE_ACCESS.equals(parseClaims(token).get(CLAIM_PURPOSE, String.class));
    }

    /** False for a malformed, tampered or expired token, so callers can answer 401. */
    public boolean isTempToken(String token) {
        try {
            return PURPOSE_2FA_PENDING.equals(parseClaims(token).get(CLAIM_PURPOSE, String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public UUID extractUserId(String token) {
        return UUID.fromString(parseClaims(token).getSubject());
    }

    public String extractEmail(String token) {
        return parseClaims(token).get(CLAIM_EMAIL, String.class);
    }

    public String extractRole(String token) {
        return parseClaims(token).get(CLAIM_ROLE, String.class);
    }
}
