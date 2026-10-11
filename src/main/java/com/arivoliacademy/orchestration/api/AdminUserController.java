package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.AdminUserService;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.client.dto.auth.AuthGrantableRoleClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppAssignRoleRequest;
import com.arivoliacademy.orchestration.dto.request.AppCreateUserRequest;
import com.arivoliacademy.orchestration.dto.request.AppUpdateUserStatusRequest;
import com.arivoliacademy.orchestration.dto.response.AppAdminUserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;
    private final AuthorizationSupport authorizationSupport;

    @GetMapping
    public ApiResponse<PageResponse<AppAdminUserResponse>> listUsers(
            HttpServletRequest request,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(adminUserService.listUsers(authorization, search, roleCode, status, page, size));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AppAdminUserResponse>> createUser(
            HttpServletRequest request,
            @Valid @RequestBody AppCreateUserRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponseHelper.created(adminUserService.createUser(authorization, body));
    }

    @PatchMapping("/{userId}/status")
    public ApiResponse<AppAdminUserResponse> updateStatus(
            HttpServletRequest request,
            @PathVariable String userId,
            @Valid @RequestBody AppUpdateUserStatusRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(adminUserService.updateStatus(authorization, userId, body));
    }

    @GetMapping("/lookup")
    public ApiResponse<AppAdminUserResponse> lookupUser(HttpServletRequest request, @RequestParam String identifier) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(adminUserService.lookupUser(authorization, identifier));
    }

    @GetMapping("/grantable-roles")
    public ApiResponse<List<AuthGrantableRoleClientResponse>> grantableRoles(HttpServletRequest request) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(adminUserService.grantableRoles(authorization));
    }

    @GetMapping("/{userId}/role-assignments")
    public ApiResponse<List<AppAdminUserResponse.Assignment>> listAssignments(
            HttpServletRequest request,
            @PathVariable String userId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(adminUserService.listAssignments(authorization, userId));
    }

    @PostMapping("/{userId}/role-assignments")
    public ResponseEntity<ApiResponse<AppAdminUserResponse.Assignment>> assignRole(
            HttpServletRequest request,
            @PathVariable String userId,
            @Valid @RequestBody AppAssignRoleRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponseHelper.created(adminUserService.assignRole(authorization, userId, body));
    }

    @DeleteMapping("/{userId}/role-assignments/{assignmentId}")
    public ApiResponse<Void> revokeRole(
            HttpServletRequest request,
            @PathVariable String userId,
            @PathVariable Long assignmentId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        adminUserService.revokeRole(authorization, userId, assignmentId);
        return ApiResponse.success("Access removed", null);
    }
}
