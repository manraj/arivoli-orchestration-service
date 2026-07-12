package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.orchestration.config.SessionProperties;
import com.arivoliacademy.orchestration.dto.response.AppAuthResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SessionCookieService {

    public static final String BEARER_PREFIX = "Bearer ";

    private final SessionProperties sessionProperties;

    public void establishSession(HttpServletResponse response, AppAuthResponse authResponse) {
        if (authResponse == null) {
            return;
        }
        writeAccessCookie(response, authResponse.getAccessToken());
        writeRefreshCookie(response, authResponse.getRefreshToken());
    }

    public void clearSession(HttpServletResponse response) {
        clearCookie(response, sessionProperties.getAccessCookieName());
        clearCookie(response, sessionProperties.getRefreshCookieName());
    }

    public void touchSession(HttpServletRequest request, HttpServletResponse response) {
        readAccessToken(request).ifPresent(token -> writeAccessCookie(response, token));
        readRefreshToken(request).ifPresent(token -> writeRefreshCookie(response, token));
    }

    public Optional<String> readAccessToken(HttpServletRequest request) {
        return readCookie(request, sessionProperties.getAccessCookieName());
    }

    public Optional<String> readRefreshToken(HttpServletRequest request) {
        return readCookie(request, sessionProperties.getRefreshCookieName());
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

    private void writeAccessCookie(HttpServletResponse response, String accessToken) {
        if (!StringUtils.hasText(accessToken)) {
            return;
        }
        response.addHeader(HttpHeaders.SET_COOKIE, buildCookie(
                sessionProperties.getAccessCookieName(),
                accessToken,
                Duration.ofSeconds(sessionProperties.getIdleTimeoutSeconds())
        ).toString());
    }

    private void writeRefreshCookie(HttpServletResponse response, String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            return;
        }
        response.addHeader(HttpHeaders.SET_COOKIE, buildCookie(
                sessionProperties.getRefreshCookieName(),
                refreshToken,
                Duration.ofSeconds(sessionProperties.getIdleTimeoutSeconds())
        ).toString());
    }

    private void clearCookie(HttpServletResponse response, String name) {
        response.addHeader(HttpHeaders.SET_COOKIE, buildCookie(name, "", Duration.ZERO).toString());
    }

    private ResponseCookie buildCookie(String name, String value, Duration maxAge) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, value)
                .httpOnly(sessionProperties.isCookieHttpOnly())
                .secure(sessionProperties.isCookieSecure())
                .path(sessionProperties.getCookiePath())
                .maxAge(maxAge)
                .sameSite(sessionProperties.getCookieSameSite());
        return builder.build();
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
}
