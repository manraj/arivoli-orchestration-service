package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.orchestration.config.SessionProperties;
import com.arivoliacademy.orchestration.dto.response.AppAuthResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.Optional;

/**
 * Browser session cookies for the public auth facade.
 * <p>
 * Firebase Hosting (used for {@code arivoliacademy.com/app-api/**} → Cloud Run) strips every
 * request cookie except {@code __session}. Access + refresh tokens are therefore stored together
 * in that single cookie (Base64 JSON). Local/dev without Firebase works the same way.
 */
@Service
@RequiredArgsConstructor
public class SessionCookieService {

    public static final String BEARER_PREFIX = "Bearer ";

    /** Legacy cookie names cleared so old production clients drop them. */
    private static final String LEGACY_ACCESS_COOKIE = "ARIVOLI_ACCESS_TOKEN";
    private static final String LEGACY_REFRESH_COOKIE = "ARIVOLI_REFRESH_TOKEN";

    private final SessionProperties sessionProperties;
    private final ObjectMapper objectMapper;

    public void establishSession(HttpServletResponse response, AppAuthResponse authResponse) {
        if (authResponse == null) {
            return;
        }
        writeSessionCookie(response, authResponse.getAccessToken(), authResponse.getRefreshToken());
        clearLegacyCookies(response);
        markPrivateCache(response);
    }

    public void clearSession(HttpServletResponse response) {
        clearCookie(response, sessionProperties.getCookieName());
        clearLegacyCookies(response);
        markPrivateCache(response);
    }

    public void touchSession(HttpServletRequest request, HttpServletResponse response) {
        Optional<SessionPayload> payload = readSessionPayload(request);
        if (payload.isEmpty()) {
            return;
        }
        SessionPayload session = payload.get();
        writeSessionCookie(response, session.accessToken(), session.refreshToken());
        markPrivateCache(response);
    }

    /** True when this response already sets or clears the session cookie (e.g. new tokens after a scope switch). */
    public boolean isSessionCookieWritten(HttpServletResponse response) {
        String prefix = sessionProperties.getCookieName() + "=";
        return response.getHeaders(HttpHeaders.SET_COOKIE).stream().anyMatch(header -> header.startsWith(prefix));
    }

    public Optional<String> readAccessToken(HttpServletRequest request) {
        return readSessionPayload(request).map(SessionPayload::accessToken).filter(StringUtils::hasText);
    }

    public Optional<String> readRefreshToken(HttpServletRequest request) {
        return readSessionPayload(request).map(SessionPayload::refreshToken).filter(StringUtils::hasText);
    }

    public Optional<String> resolveAuthorization(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header)) {
            return Optional.of(header);
        }
        return readAccessToken(request).map(token -> BEARER_PREFIX + token);
    }

    public String bearerToken(String accessToken) {
        if (!StringUtils.hasText(accessToken)) {
            return null;
        }
        if (accessToken.startsWith(BEARER_PREFIX)) {
            return accessToken;
        }
        return BEARER_PREFIX + accessToken;
    }

    private void writeSessionCookie(HttpServletResponse response, String accessToken, String refreshToken) {
        if (!StringUtils.hasText(accessToken)) {
            return;
        }
        String value;
        try {
            String json = objectMapper.writeValueAsString(new SessionPayload(
                    accessToken,
                    StringUtils.hasText(refreshToken) ? refreshToken : null
            ));
            // ResponseCookie rejects quotes; Base64 keeps the value RFC-compliant.
            value = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to serialize session cookie", ex);
        }
        response.addHeader(HttpHeaders.SET_COOKIE, buildCookie(
                sessionProperties.getCookieName(),
                value,
                Duration.ofSeconds(sessionProperties.getIdleTimeoutSeconds())
        ).toString());
    }

    private void clearLegacyCookies(HttpServletResponse response) {
        clearCookie(response, LEGACY_ACCESS_COOKIE);
        clearCookie(response, LEGACY_REFRESH_COOKIE);
    }

    private void clearCookie(HttpServletResponse response, String name) {
        response.addHeader(HttpHeaders.SET_COOKIE, buildCookie(name, "", Duration.ZERO).toString());
    }

    private void markPrivateCache(HttpServletResponse response) {
        // Required when __session varies CDN cache keys on Firebase Hosting.
        response.setHeader(HttpHeaders.CACHE_CONTROL, "private");
    }

    private ResponseCookie buildCookie(String name, String value, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(sessionProperties.isCookieHttpOnly())
                .secure(sessionProperties.isCookieSecure())
                .path(sessionProperties.getCookiePath())
                .maxAge(maxAge)
                .sameSite(sessionProperties.getCookieSameSite())
                .build();
    }

    private Optional<SessionPayload> readSessionPayload(HttpServletRequest request) {
        return readCookie(request, sessionProperties.getCookieName()).flatMap(raw -> {
            try {
                byte[] decoded = Base64.getUrlDecoder().decode(raw);
                SessionPayload payload = objectMapper.readValue(decoded, SessionPayload.class);
                if (payload == null || !StringUtils.hasText(payload.accessToken())) {
                    return Optional.empty();
                }
                return Optional.of(payload);
            } catch (IllegalArgumentException | IOException ex) {
                return Optional.empty();
            }
        });
    }

    private Optional<String> readCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null || cookies.length == 0) {
            return Optional.empty();
        }
        return Arrays.stream(cookies)
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(StringUtils::hasText)
                .findFirst();
    }

    /**
     * Compact JSON shape kept short for cookie size limits (~4KB).
     */
    public record SessionPayload(String accessToken, String refreshToken) {
    }
}
