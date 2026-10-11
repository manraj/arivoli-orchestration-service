package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.exception.UnauthorizedException;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.AccessScopeService;
import com.arivoliacademy.orchestration.application.AppOrchestrationService;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.SessionCookieService;
import com.arivoliacademy.orchestration.application.TenantApplicationGate;
import com.arivoliacademy.orchestration.dto.request.AppChangePasswordRequest;
import com.arivoliacademy.orchestration.dto.request.AppLogoutRequest;
import com.arivoliacademy.orchestration.dto.request.AppSigninRequest;
import com.arivoliacademy.orchestration.dto.request.AppSignupRequest;
import com.arivoliacademy.orchestration.dto.request.AppSwitchScopeRequest;
import com.arivoliacademy.orchestration.dto.response.AppAuthResponse;
import com.arivoliacademy.orchestration.dto.response.AppMeResponse;
import com.arivoliacademy.orchestration.dto.response.AppScopeOptionsResponse;
import com.arivoliacademy.orchestration.dto.response.AppUserResponse;
import com.arivoliacademy.orchestration.dto.response.AuthActionResponse;
import com.arivoliacademy.orchestration.dto.response.AuthSessionResponse;
import com.arivoliacademy.orchestration.dto.response.AuthUserSummaryResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public auth facade for browser clients (login UI, integrations).
 * Establishes HttpOnly session cookies — tokens are not returned in JSON.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthPublicController {

    private final AppOrchestrationService appOrchestrationService;
    private final AccessScopeService accessScopeService;
    private final AuthorizationSupport authorizationSupport;
    private final SessionCookieService sessionCookieService;
    private final TenantApplicationGate tenantApplicationGate;

    @PostMapping("/login")
    public ApiResponse<AuthActionResponse> login(
            @Valid @RequestBody AppSigninRequest request,
            HttpServletResponse response
    ) {
        AppAuthResponse authResponse = appOrchestrationService.signin(request);
        sessionCookieService.establishSession(response, authResponse);
        return ApiResponse.success("Signed in successfully", toAuthActionResponse(authResponse));
    }

    /** Retires a temporary password (sign-in answers PASSWORD_CHANGE_REQUIRED) and signs the user in. */
    @PostMapping("/password/change")
    public ApiResponse<AuthActionResponse> changePassword(
            @Valid @RequestBody AppChangePasswordRequest request,
            HttpServletResponse response
    ) {
        AppAuthResponse authResponse = appOrchestrationService.changePassword(request);
        sessionCookieService.establishSession(response, authResponse);
        return ApiResponse.success("Password changed successfully", toAuthActionResponse(authResponse));
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AuthActionResponse>> signup(
            @Valid @RequestBody AppSignupRequest request,
            HttpServletResponse response
    ) {
        AppAuthResponse authResponse = appOrchestrationService.signup(request);
        sessionCookieService.establishSession(response, authResponse);
        return ApiResponseHelper.created(toAuthActionResponse(authResponse));
    }

    @GetMapping("/session")
    public ApiResponse<AuthSessionResponse> session(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String authorization = sessionCookieService.resolveAuthorization(request).orElse(null);
        if (!StringUtils.hasText(authorization)) {
            return ApiResponse.success(AuthSessionResponse.unauthenticated());
        }

        try {
            AppMeResponse me = appOrchestrationService.me(authorization);
            sessionCookieService.touchSession(request, response);
            return ApiResponse.success(toSessionResponse(authorization, me));
        } catch (RuntimeException ex) {
            // Try refresh-token cookie if access token is no longer valid.
            return refreshSessionFromCookie(request, response);
        }
    }

    /** Levels the user holds roles in, plus the active level, with display names. */
    @GetMapping("/scopes")
    public ApiResponse<AppScopeOptionsResponse> scopes(HttpServletRequest request) {
        return ApiResponse.success(accessScopeService.listScopes(authorizationSupport.requireAuthorization(request)));
    }

    /** Moves the session to another level and reissues the session cookie. */
    @PostMapping("/scope")
    public ApiResponse<AuthSessionResponse> switchScope(
            @Valid @RequestBody AppSwitchScopeRequest body,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        String refreshToken = sessionCookieService.readRefreshToken(request)
                .orElseThrow(() -> new UnauthorizedException("Session has expired. Sign in again."));
        AppAuthResponse switched = accessScopeService.switchScope(authorization, refreshToken, body);
        sessionCookieService.establishSession(response, switched);
        String switchedAuthorization = sessionCookieService.bearerToken(switched.getAccessToken());
        return ApiResponse.success(
                "Access level switched",
                toSessionResponse(switchedAuthorization, appOrchestrationService.me(switchedAuthorization))
        );
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        sessionCookieService.readRefreshToken(request).ifPresent(refreshToken -> {
            try {
                String authorization = sessionCookieService.resolveAuthorization(request).orElse("Bearer ");
                appOrchestrationService.logout(authorization, new AppLogoutRequest(refreshToken));
            } catch (RuntimeException ignored) {
                // Always clear cookies even if downstream logout fails.
            }
        });
        sessionCookieService.clearSession(response);
        return ApiResponse.success("Logged out successfully", null);
    }

    private ApiResponse<AuthSessionResponse> refreshSessionFromCookie(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        return sessionCookieService.readRefreshToken(request)
                .map(refreshToken -> {
                    try {
                        AppAuthResponse refreshed = appOrchestrationService.refresh(
                                new com.arivoliacademy.orchestration.dto.request.AppTokenRefreshRequest(refreshToken)
                        );
                        sessionCookieService.establishSession(response, refreshed);
                        String authorization = sessionCookieService.bearerToken(refreshed.getAccessToken());
                        AppMeResponse me = appOrchestrationService.me(authorization);
                        return ApiResponse.success(toSessionResponse(authorization, me));
                    } catch (RuntimeException ex) {
                        sessionCookieService.clearSession(response);
                        return ApiResponse.success(AuthSessionResponse.unauthenticated());
                    }
                })
                .orElseGet(() -> {
                    sessionCookieService.clearSession(response);
                    return ApiResponse.success(AuthSessionResponse.unauthenticated());
                });
    }

    private AuthActionResponse toAuthActionResponse(AppAuthResponse authResponse) {
        return AuthActionResponse.builder()
                .authenticated(true)
                .onboardingRequired(authResponse.isOnboardingRequired())
                .build();
    }

    private AuthSessionResponse toSessionResponse(String authorization, AppMeResponse me) {
        AuthUserSummaryResponse user = null;
        AppUserResponse identity = me.getIdentity();
        if (identity != null) {
            user = AuthUserSummaryResponse.builder()
                    .userId(identity.getUserId())
                    .username(identity.getUsername())
                    .email(identity.getEmail())
                    .displayName(identity.getDisplayName())
                    .roles(identity.getRoles())
                    .permissions(identity.getPermissions())
                    .tenantId(identity.getTenantId())
                    .organizationId(identity.getOrganizationId())
                    .organizationIds(identity.getOrganizationIds())
                    .organizationUnitId(identity.getOrganizationUnitId())
                    .organizationUnitIds(identity.getOrganizationUnitIds())
                    .scopeLevel(identity.getScopeLevel())
                    .build();
        }

        String tenantId = identity != null ? identity.getTenantId() : null;
        return AuthSessionResponse.builder()
                .authenticated(true)
                .user(user)
                .scope(accessScopeService.describeActive(authorization, identity))
                .enabledApplications(StringUtils.hasText(tenantId)
                        ? tenantApplicationGate.findEnabledApplications(authorization, tenantId).orElse(null)
                        : null)
                .onboardingRequired(me.isOnboardingRequired())
                .build();
    }
}
