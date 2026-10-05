package com.arivoliacademy.orchestration.client;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthLogoutClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSetupSuperAdminClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSigninClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSignupClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSwitchScopeClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthUserScopesClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenRefreshClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthenticatedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.SetupRequiredClientResponse;
import com.arivoliacademy.orchestration.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(
        name = "authServiceClient",
        url = "${services.auth.base-url}",
        configuration = FeignClientConfiguration.class
)
public interface AuthServiceClient {

    @PostMapping("/api/auth/v1/signup")
    ApiResponse<AuthTokenClientResponse> signup(@RequestBody AuthSignupClientRequest request);

    @PostMapping("/api/auth/v1/signin")
    ApiResponse<AuthTokenClientResponse> signin(@RequestBody AuthSigninClientRequest request);

    @PostMapping("/api/auth/v1/refresh")
    ApiResponse<AuthTokenClientResponse> refresh(@RequestBody AuthTokenRefreshClientRequest request);

    @PostMapping("/api/auth/v1/logout")
    ApiResponse<Void> logout(
            @RequestHeader("Authorization") String authorization,
            @RequestBody AuthLogoutClientRequest request
    );

    @GetMapping("/api/auth/v1/me")
    ApiResponse<AuthenticatedUserClientResponse> me(@RequestHeader("Authorization") String authorization);

    @GetMapping("/api/auth/v1/me/scopes")
    ApiResponse<AuthUserScopesClientResponse> myScopes(@RequestHeader("Authorization") String authorization);

    @PostMapping("/api/auth/v1/me/scope")
    ApiResponse<AuthTokenClientResponse> switchScope(
            @RequestHeader("Authorization") String authorization,
            @RequestBody AuthSwitchScopeClientRequest request
    );

    @GetMapping("/api/auth/v1/setup-required")
    ApiResponse<SetupRequiredClientResponse> setupRequired();

    @PostMapping("/api/auth/v1/setup-superadmin")
    ApiResponse<AuthTokenClientResponse> setupSuperAdmin(@RequestBody AuthSetupSuperAdminClientRequest request);
}
