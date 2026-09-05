package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.exception.UnauthorizedException;
import com.arivoliacademy.maan.security.context.CurrentUserContext;
import com.arivoliacademy.maan.security.model.AuthenticatedUser;
import com.arivoliacademy.orchestration.config.OrchestrationDebugProperties;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Optional;
import java.util.Set;

/**
 * Resolves Bearer tokens from the Authorization header or {@code __session} cookie wrapper.
 */
@Component
@RequiredArgsConstructor
public class AuthorizationSupport {

    private static final Logger log = LoggerFactory.getLogger(AuthorizationSupport.class);

    private final SessionCookieService sessionCookieService;
    private final OrchestrationDebugProperties debugProperties;

    public String requireAuthorization(HttpServletRequest request) {
        return resolveAuthorization(request).orElseThrow(() -> {
            log.warn(
                    "Authenticated route called without credentials: method={} uri={}",
                    request.getMethod(),
                    request.getRequestURI()
            );
            return new UnauthorizedException(
                    "Authentication required for " + request.getRequestURI()
                            + ". Sign in via /app-api/auth/login. Browser clients must send credentials "
                            + "(session cookie __session)."
            );
        });
    }

    public Optional<String> resolveAuthorization(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header)) {
            logDebugAuth(request, header);
            return Optional.of(header);
        }
        Optional<String> fromSession = sessionCookieService.resolveAuthorization(request);
        fromSession.ifPresent(token -> logDebugAuth(request, token));
        return fromSession;
    }

    private void logDebugAuth(HttpServletRequest request, String authorization) {
        if (!debugProperties.isDownstream()) {
            return;
        }
        AuthenticatedUser user = CurrentUserContext.get();
        Set<String> roles = user != null ? user.roles() : Set.of();
        Set<String> permissions = user != null ? user.permissions() : Set.of();
        log.debug(
                "Auth resolved for {} {}: userId={} roles={} permissions={} bearerPresent={}",
                request.getMethod(),
                request.getRequestURI(),
                user != null ? user.userId() : "unresolved",
                roles,
                permissions,
                StringUtils.hasText(authorization)
        );
    }
}
