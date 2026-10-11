package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthAssignRoleClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthCreateUserClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthGrantableRoleClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthRoleAssignmentClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthScopedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthUpdateUserStatusClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthUserScopesClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.ScopeClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppAssignRoleRequest;
import com.arivoliacademy.orchestration.dto.request.AppCreateUserRequest;
import com.arivoliacademy.orchestration.dto.request.AppUpdateUserStatusRequest;
import com.arivoliacademy.orchestration.dto.response.AppAccessScopeResponse;
import com.arivoliacademy.orchestration.dto.response.AppAdminUserResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

/**
 * Users and their role assignments as seen from the caller's access level, with tenant / organization / store names
 * on each assignment. The auth service enforces who may see or grant what.
 */
@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final AuthClientSupport authClientSupport;
    private final AccessScopeService accessScopeService;

    public PageResponse<AppAdminUserResponse> listUsers(
            String authorization,
            String search,
            String roleCode,
            String status,
            int page,
            int size
    ) {
        PageResponse<AuthScopedUserClientResponse> users = callAuth(() -> authClientSupport.client()
                .listUsers(authorization, search, roleCode, status, page, size));
        List<AppAdminUserResponse> content = describeUsers(authorization, users.content());
        return PageResponse.of(content, users.page(), users.size(), users.totalElements());
    }

    /** Exact username or email match, so access can be granted to someone not yet at the caller's level. */
    public AppAdminUserResponse lookupUser(String authorization, String identifier) {
        AuthScopedUserClientResponse user = callAuth(() -> authClientSupport.client()
                .lookupUser(authorization, identifier));
        return describeUsers(authorization, List.of(user)).get(0);
    }

    /** Creates the account with a temporary password and its first role at a place inside the caller's level. */
    public AppAdminUserResponse createUser(String authorization, AppCreateUserRequest request) {
        ScopeClientResponse place = accessScopeService.completeScope(
                authorization, request.tenantId(), request.organizationId(), request.organizationUnitId());
        AuthScopedUserClientResponse created = callAuth(() -> authClientSupport.client().createUser(
                authorization,
                new AuthCreateUserClientRequest(
                        request.username().trim(),
                        request.email().trim(),
                        request.displayName().trim(),
                        request.temporaryPassword(),
                        request.roleCode().trim(),
                        place.getTenantId(),
                        place.getOrganizationId(),
                        place.getOrganizationUnitId())
        ));
        return describeUsers(authorization, List.of(created)).get(0);
    }

    public AppAdminUserResponse updateStatus(String authorization, String userId, AppUpdateUserStatusRequest request) {
        AuthScopedUserClientResponse updated = callAuth(() -> authClientSupport.client().updateUserStatus(
                authorization, userId, new AuthUpdateUserStatusClientRequest(request.status())));
        return describeUsers(authorization, List.of(updated)).get(0);
    }

    public List<AuthGrantableRoleClientResponse> grantableRoles(String authorization) {
        return callAuth(() -> authClientSupport.client().grantableRoles(authorization));
    }

    /** Active assignments inside the caller's level. */
    public List<AppAdminUserResponse.Assignment> listAssignments(String authorization, String userId) {
        List<AuthRoleAssignmentClientResponse> assignments = callAuth(() -> authClientSupport.client()
                .listRoleAssignments(authorization, userId)).stream()
                .filter(AuthRoleAssignmentClientResponse::isActive)
                .toList();
        List<AppAccessScopeResponse> scopes = accessScopeService.describeScopes(authorization,
                assignments.stream().map(AdminUserService::scopeOf).toList());
        List<AppAdminUserResponse.Assignment> described = new ArrayList<>();
        for (int i = 0; i < assignments.size(); i++) {
            described.add(toAssignment(assignments.get(i).getId(), assignments.get(i).getRoleCode(), scopes.get(i)));
        }
        return described;
    }

    public AppAdminUserResponse.Assignment assignRole(String authorization, String userId, AppAssignRoleRequest request) {
        ScopeClientResponse place = accessScopeService.completeScope(
                authorization, request.tenantId(), request.organizationId(), request.organizationUnitId());
        AuthRoleAssignmentClientResponse saved = callAuth(() -> authClientSupport.client().assignRole(
                authorization,
                userId,
                new AuthAssignRoleClientRequest(request.roleCode().trim(), place.getTenantId(),
                        place.getOrganizationId(), place.getOrganizationUnitId())
        ));
        AppAccessScopeResponse scope = accessScopeService.describeScopes(authorization, List.of(scopeOf(saved))).get(0);
        return toAssignment(saved.getId(), saved.getRoleCode(), scope);
    }

    public void revokeRole(String authorization, String userId, Long assignmentId) {
        try {
            authClientSupport.client().revokeRole(authorization, userId, assignmentId);
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
    }

    private List<AppAdminUserResponse> describeUsers(String authorization, List<AuthScopedUserClientResponse> users) {
        List<ScopeClientResponse> allScopes = users.stream()
                .flatMap(user -> user.getAssignments().stream())
                .map(AuthUserScopesClientResponse.Assignment::getScope)
                .toList();
        Iterator<AppAccessScopeResponse> scopes = accessScopeService.describeScopes(authorization, allScopes).iterator();

        List<AppAdminUserResponse> described = new ArrayList<>();
        for (AuthScopedUserClientResponse user : users) {
            List<AppAdminUserResponse.Assignment> assignments = new ArrayList<>();
            for (AuthUserScopesClientResponse.Assignment assignment : user.getAssignments()) {
                assignments.add(toAssignment(assignment.getAssignmentId(), assignment.getRoleCode(), scopes.next()));
            }
            described.add(toResponse(user, assignments));
        }
        return described;
    }

    private <T> T callAuth(Supplier<ApiResponse<T>> call) {
        try {
            return authClientSupport.requireData(call.get());
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
    }

    private static ScopeClientResponse scopeOf(AuthRoleAssignmentClientResponse assignment) {
        return ScopeClientResponse.builder()
                .tenantId(assignment.getTenantId())
                .organizationId(assignment.getOrganizationId())
                .organizationUnitId(assignment.getOrganizationUnitId())
                .build();
    }

    private static AppAdminUserResponse.Assignment toAssignment(
            Long assignmentId, String roleCode, AppAccessScopeResponse scope
    ) {
        return AppAdminUserResponse.Assignment.builder()
                .assignmentId(assignmentId)
                .roleCode(roleCode)
                .scope(scope)
                .build();
    }

    private static AppAdminUserResponse toResponse(
            AuthScopedUserClientResponse user, List<AppAdminUserResponse.Assignment> assignments
    ) {
        return AppAdminUserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .status(user.getStatus())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .assignments(assignments)
                .build();
    }
}
