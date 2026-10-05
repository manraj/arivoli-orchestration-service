package com.arivoliacademy.orchestration.config;

import com.arivoliacademy.orchestration.application.SessionCookieService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/**
 * Maps HttpOnly session cookies to an Authorization Bearer header for JWT security
 * and Feign forwarding, then slides cookie expiry on successful responses.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
@RequiredArgsConstructor
public class SessionCookieAuthenticationFilter extends OncePerRequestFilter {

    private final SessionCookieService sessionCookieService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        HttpServletRequest effectiveRequest = request;

        if (!StringUtils.hasText(request.getHeader(HttpHeaders.AUTHORIZATION))) {
            String authorization = sessionCookieService.resolveAuthorization(request).orElse(null);
            if (StringUtils.hasText(authorization)) {
                effectiveRequest = new AuthorizationHeaderRequestWrapper(request, authorization);
            }
        }

        filterChain.doFilter(effectiveRequest, response);

        if (response.getStatus() < 400
                && !sessionCookieService.isSessionCookieWritten(response)
                && sessionCookieService.readAccessToken(request).isPresent()) {
            sessionCookieService.touchSession(request, response);
        }
    }

    private static final class AuthorizationHeaderRequestWrapper extends HttpServletRequestWrapper {

        private final String authorization;

        private AuthorizationHeaderRequestWrapper(HttpServletRequest request, String authorization) {
            super(request);
            this.authorization = authorization;
        }

        @Override
        public String getHeader(String name) {
            if (HttpHeaders.AUTHORIZATION.equalsIgnoreCase(name)) {
                return authorization;
            }
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (HttpHeaders.AUTHORIZATION.equalsIgnoreCase(name)) {
                return Collections.enumeration(List.of(authorization));
            }
            return super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            List<String> names = Collections.list(super.getHeaderNames());
            boolean hasAuthorization = names.stream()
                    .anyMatch(HttpHeaders.AUTHORIZATION::equalsIgnoreCase);
            if (!hasAuthorization) {
                names.add(HttpHeaders.AUTHORIZATION);
            }
            return Collections.enumeration(names);
        }
    }
}
