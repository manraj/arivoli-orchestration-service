package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.application.AppOrchestrationService;
import com.arivoliacademy.orchestration.dto.request.AppCreateProfileRequest;
import com.arivoliacademy.orchestration.dto.request.AppLogoutRequest;
import com.arivoliacademy.orchestration.dto.request.AppSetupSuperAdminRequest;
import com.arivoliacademy.orchestration.dto.request.AppSigninRequest;
import com.arivoliacademy.orchestration.dto.request.AppSignupRequest;
import com.arivoliacademy.orchestration.dto.request.AppTokenRefreshRequest;
import com.arivoliacademy.orchestration.dto.request.AppUpdateContactRequest;
import com.arivoliacademy.orchestration.dto.request.AppUpdatePreferenceRequest;
import com.arivoliacademy.orchestration.dto.response.AppAuthResponse;
import com.arivoliacademy.orchestration.dto.response.AppDashboardResponse;
import com.arivoliacademy.orchestration.dto.response.AppMeResponse;
import com.arivoliacademy.orchestration.dto.response.AppOnboardingResponse;
import com.arivoliacademy.orchestration.dto.response.AppSetupRequiredResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class AppController {

    private final AppOrchestrationService appOrchestrationService;

    @GetMapping("/setup-required")
    public ApiResponse<AppSetupRequiredResponse> setupRequired() {
        return ApiResponse.success(appOrchestrationService.setupRequired());
    }

    @PostMapping("/setup-superadmin")
    public ResponseEntity<ApiResponse<AppAuthResponse>> setupSuperAdmin(
            @Valid @RequestBody AppSetupSuperAdminRequest request
    ) {
        return ApiResponseHelper.created(appOrchestrationService.setupSuperAdmin(request));
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AppAuthResponse>> signup(@Valid @RequestBody AppSignupRequest request) {
        return ApiResponseHelper.created(appOrchestrationService.signup(request));
    }

    @PostMapping("/signin")
    public ApiResponse<AppAuthResponse> signin(@Valid @RequestBody AppSigninRequest request) {
        return ApiResponse.success("Signed in successfully", appOrchestrationService.signin(request));
    }

    @PostMapping("/refresh")
    public ApiResponse<AppAuthResponse> refresh(@Valid @RequestBody AppTokenRefreshRequest request) {
        return ApiResponse.success("Token refreshed successfully", appOrchestrationService.refresh(request));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @Valid @RequestBody AppLogoutRequest request
    ) {
        appOrchestrationService.logout(authorization, request);
        return ApiResponse.success("Logged out successfully", null);
    }

    @GetMapping("/me")
    public ApiResponse<AppMeResponse> me(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ApiResponse.success(appOrchestrationService.me(authorization));
    }

    @GetMapping("/dashboard")
    public ApiResponse<AppDashboardResponse> dashboard(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization
    ) {
        return ApiResponse.success(appOrchestrationService.dashboard(authorization));
    }

    @PostMapping("/onboarding/profile")
    public ResponseEntity<ApiResponse<AppOnboardingResponse>> createProfile(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @Valid @RequestBody AppCreateProfileRequest request
    ) {
        return ApiResponseHelper.created(appOrchestrationService.createProfile(authorization, request));
    }

    @PutMapping("/onboarding/contact")
    public ApiResponse<AppOnboardingResponse> updateContact(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @Valid @RequestBody AppUpdateContactRequest request
    ) {
        return ApiResponse.success(appOrchestrationService.updateContact(authorization, request));
    }

    @PutMapping("/onboarding/preferences")
    public ApiResponse<AppOnboardingResponse> updatePreferences(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @Valid @RequestBody AppUpdatePreferenceRequest request
    ) {
        return ApiResponse.success(appOrchestrationService.updatePreferences(authorization, request));
    }
}
