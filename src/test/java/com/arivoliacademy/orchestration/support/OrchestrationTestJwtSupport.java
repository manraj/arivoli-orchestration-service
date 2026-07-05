package com.arivoliacademy.orchestration.support;

import com.arivoliacademy.maan.security.jwt.JwtClaimsExtractor;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class OrchestrationTestJwtSupport {

    public static final String TEST_SECRET =
            "test-secret-key-must-be-at-least-256-bits-long-for-hmac-sha256";

    private static final String ISSUER = "arivoli-academy";

    private OrchestrationTestJwtSupport() {
    }

    public static String bearerToken(String authUserId) {
        return "Bearer " + accessToken(authUserId);
    }

    public static String accessToken(String authUserId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(ISSUER)
                .subject(authUserId)
                .claim(JwtClaimsExtractor.CLAIM_USERNAME, "user-" + authUserId.substring(0, 8))
                .claim(JwtClaimsExtractor.CLAIM_EMAIL, authUserId + "@example.com")
                .claim(JwtClaimsExtractor.CLAIM_DISPLAY_NAME, "Test User")
                .claim(JwtClaimsExtractor.CLAIM_ROLES, List.of("USER"))
                .claim(JwtClaimsExtractor.CLAIM_PERMISSIONS, List.of(
                        "USER_PROFILE_VIEW",
                        "USER_PROFILE_CREATE",
                        "USER_PROFILE_UPDATE"
                ))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(3600)))
                .signWith(signingKey())
                .compact();
    }

    public static String randomAuthUserId() {
        return UUID.randomUUID().toString();
    }

    private static SecretKey signingKey() {
        return Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
    }
}
