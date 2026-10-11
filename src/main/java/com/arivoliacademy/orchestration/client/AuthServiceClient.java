package com.arivoliacademy.orchestration.client;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthAssignRoleClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthChangePasswordClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthCreateUserClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthGrantableRoleClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthLogoutClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthRoleAssignmentClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthScopedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSetupSuperAdminClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSigninClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSignupClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSwitchScopeClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthUpdateUserStatusClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthUserScopesClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenRefreshClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthenticatedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.SetupRequiredClientResponse;
import com.arivoliacademy.orchestration.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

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

    @PostMapping("/api/auth/v1/password/change")
    ApiResponse<AuthTokenClientResponse> changePassword(@RequestBody AuthChangePasswordClientRequest request);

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

    @GetMapping("/api/auth/v1/users")
    ApiResponse<PageResponse<AuthScopedUserClientResponse>> listUsers(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "roleCode", required = false) String roleCode,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    @PostMapping("/api/auth/v1/users")
    ApiResponse<AuthScopedUserClientResponse> createUser(
            @RequestHeader("Authorization") String authorization,
            @RequestBody AuthCreateUserClientRequest request
    );

    @PatchMapping("/api/auth/v1/users/{userId}/status")
    ApiResponse<AuthScopedUserClientResponse> updateUserStatus(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("userId") String userId,
            @RequestBody AuthUpdateUserStatusClientRequest request
    );

    @GetMapping("/api/auth/v1/users/lookup")
    ApiResponse<AuthScopedUserClientResponse> lookupUser(
            @RequestHeader("Authorization") String authorization,
            @RequestParam("identifier") String identifier
    );

    @GetMapping("/api/auth/v1/me/grantable-roles")
    ApiResponse<List<AuthGrantableRoleClientResponse>> grantableRoles(
            @RequestHeader("Authorization") String authorization
    );

    @GetMapping("/api/auth/v1/users/{userId}/role-assignments")
    ApiResponse<List<AuthRoleAssignmentClientResponse>> listRoleAssignments(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("userId") String userId
    );

    @PostMapping("/api/auth/v1/users/{userId}/role-assignments")
    ApiResponse<AuthRoleAssignmentClientResponse> assignRole(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("userId") String userId,
            @RequestBody AuthAssignRoleClientRequest request
    );

    @DeleteMapping("/api/auth/v1/users/{userId}/role-assignments/{assignmentId}")
    ApiResponse<Void> revokeRole(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("userId") String userId,
            @PathVariable("assignmentId") Long assignmentId
    );

    @GetMapping("/api/auth/v1/setup-required")
    ApiResponse<SetupRequiredClientResponse> setupRequired();

    @PostMapping("/api/auth/v1/setup-superadmin")
    ApiResponse<AuthTokenClientResponse> setupSuperAdmin(@RequestBody AuthSetupSuperAdminClientRequest request);
}
