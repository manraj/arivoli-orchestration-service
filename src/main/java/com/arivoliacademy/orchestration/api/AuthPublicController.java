package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.exception.UnauthorizedException;
import com.arivoliacademy.orchestration.application.AppOrchestrationService;
import com.arivoliacademy.orchestration.dto.request.AppSigninRequest;
import com.arivoliacademy.orchestration.dto.request.AppSignupRequest;
import com.arivoliacademy.orchestration.dto.response.AppAuthResponse;
import com.arivoliacademy.orchestration.dto.response.AppMeResponse;
import com.arivoliacademy.orchestration.dto.response.AppUserResponse;
import com.arivoliacademy.orchestration.dto.response.AuthActionResponse;
import com.arivoliacademy.orchestration.dto.response.AuthSessionResponse;
import com.arivoliacademy.orchestration.dto.response.AuthUserSummaryResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public auth facade for browser clients (login UI, integrations).
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthPublicController {

    private final AppOrchestrationService appOrchestrationService;

    @PostMapping("/login")
    public ApiResponse<AuthActionResponse> login(@Valid @RequestBody AppSigninRequest request) {
        AppAuthResponse authResponse = appOrchestrationService.signin(request);
        return ApiResponse.success("Signed in successfully", toAuthActionResponse(authResponse));
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AuthActionResponse>> signup(@Valid @RequestBody AppSignupRequest request) {
        AppAuthResponse authResponse = appOrchestrationService.signup(request);
        return ApiResponseHelper.created(toAuthActionResponse(authResponse));
    }

    @GetMapping("/session")
    public ApiResponse<AuthSessionResponse> session(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization
    ) {
        if (!StringUtils.hasText(authorization)) {
            return ApiResponse.success(AuthSessionResponse.unauthenticated());
        }

        try {
            AppMeResponse me = appOrchestrationService.me(authorization);
            return ApiResponse.success(toSessionResponse(me));
        } catch (UnauthorizedException ex) {
            return ApiResponse.success(AuthSessionResponse.unauthenticated());
        }
    }

    private AuthActionResponse toAuthActionResponse(AppAuthResponse authResponse) {
        return AuthActionResponse.builder()
                .authenticated(true)
                .onboardingRequired(authResponse.isOnboardingRequired())
                .build();
    }

    private AuthSessionResponse toSessionResponse(AppMeResponse me) {
        AuthUserSummaryResponse user = null;
        AppUserResponse identity = me.getIdentity();
        if (identity != null) {
            user = AuthUserSummaryResponse.builder()
                    .userId(identity.getUserId())
                    .username(identity.getUsername())
                    .email(identity.getEmail())
                    .displayName(identity.getDisplayName())
                    .build();
        }

        return AuthSessionResponse.builder()
                .authenticated(true)
                .user(user)
                .onboardingRequired(me.isOnboardingRequired())
                .build();
    }
}
