package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.orchestration.client.AuthServiceClient;
import com.arivoliacademy.orchestration.client.dto.auth.AuthAssignRoleClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthCreateUserClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthRoleAssignmentClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthScopedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthUpdateUserStatusClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthUserScopesClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.ScopeClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryEntryClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppAssignRoleRequest;
import com.arivoliacademy.orchestration.dto.request.AppCreateUserRequest;
import com.arivoliacademy.orchestration.dto.request.AppUpdateUserStatusRequest;
import com.arivoliacademy.orchestration.dto.response.AppAdminUserResponse;
import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;
import com.arivoliacademy.orchestration.mapper.OrchestrationMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminUserServiceTest {

    private static final String AUTH = "Bearer token";

    private final AuthServiceClient authServiceClient = mock(AuthServiceClient.class);
    private final OrganizationClientSupport organizationClientSupport = mock(OrganizationClientSupport.class);
    private final AuthClientSupport authClientSupport = new AuthClientSupport(authServiceClient);
    private final AdminUserService service = new AdminUserService(
            authClientSupport,
            new AccessScopeService(authClientSupport, organizationClientSupport, Mappers.getMapper(OrchestrationMapper.class))
    );

    @Test
    void addsScopeNamesToEveryAssignment() {
        when(authServiceClient.listUsers(AUTH, "ra", "STAFF", "ACTIVE", 1, 10)).thenReturn(ApiResponse.success(page(
                user("u1", assignment(1L, "ORG_ADMIN", scope("tenant-a", "org-a", null))),
                user("u2",
                        assignment(2L, "STAFF", scope("tenant-a", "org-a", "unit-a1")),
                        assignment(3L, "ORG_UNIT_ADMIN", scope("tenant-a", "org-a", "unit-a2"))))));
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());

        PageResponse<AppAdminUserResponse> result = service.listUsers(AUTH, "ra", "STAFF", "ACTIVE", 1, 10);

        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.page()).isEqualTo(1);
        AppAdminUserResponse orgAdmin = result.content().get(0);
        assertThat(orgAdmin.getAssignments()).singleElement().satisfies(assignment -> {
            assertThat(assignment.getScope().getLevel()).isEqualTo("ORGANIZATION");
            assertThat(assignment.getScope().getOrganizationName()).isEqualTo("Org A");
        });
        List<AppAdminUserResponse.Assignment> storeAssignments = result.content().get(1).getAssignments();
        assertThat(storeAssignments).extracting(AppAdminUserResponse.Assignment::getAssignmentId).containsExactly(2L, 3L);
        assertThat(storeAssignments).extracting(assignment -> assignment.getScope().getOrganizationUnitName())
                .containsExactly("Store A1", "Store A2");
        assertThat(storeAssignments.get(0).getScope().getTenantName()).isEqualTo("Tenant A");
        verify(organizationClientSupport).lookupScopeDirectory(eq(AUTH), any());
    }

    @Test
    void listsUsersWithoutNamesWhenOrganizationServiceIsDown() {
        when(authServiceClient.listUsers(AUTH, null, null, null, 0, 20)).thenReturn(ApiResponse.success(page(
                user("u1", assignment(1L, "TENANT_ADMIN", scope("tenant-a", null, null))))));
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any()))
                .thenThrow(new DownstreamServiceUnavailableException("Organization service"));

        PageResponse<AppAdminUserResponse> result = service.listUsers(AUTH, null, null, null, 0, 20);

        assertThat(result.content()).singleElement().satisfies(user -> {
            assertThat(user.getEmail()).isEqualTo("u1@example.com");
            assertThat(user.getAssignments().get(0).getScope().getTenantId()).isEqualTo("tenant-a");
            assertThat(user.getAssignments().get(0).getScope().getTenantName()).isNull();
        });
    }

    @Test
    void assignFillsParentsFromTheStoreAndReturnsNames() {
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());
        when(authServiceClient.assignRole(eq(AUTH), eq("u1"), any())).thenReturn(ApiResponse.success(
                AuthRoleAssignmentClientResponse.builder()
                        .id(7L).userId("u1").roleCode("ORG_UNIT_ADMIN")
                        .tenantId("tenant-a").organizationId("org-a").organizationUnitId("unit-a1").active(true)
                        .build()));

        AppAdminUserResponse.Assignment assignment = service.assignRole(
                AUTH, "u1", new AppAssignRoleRequest(" ORG_UNIT_ADMIN ", null, null, "unit-a1"));

        verify(authServiceClient).assignRole(AUTH, "u1",
                new AuthAssignRoleClientRequest("ORG_UNIT_ADMIN", "tenant-a", "org-a", "unit-a1"));
        assertThat(assignment.getAssignmentId()).isEqualTo(7L);
        assertThat(assignment.getScope().getLevel()).isEqualTo("ORGANIZATION_UNIT");
        assertThat(assignment.getScope().getOrganizationUnitName()).isEqualTo("Store A1");
    }

    @Test
    void assignRejectsAStoreFromAnotherOrganization() {
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());

        assertThatThrownBy(() -> service.assignRole(
                AUTH, "u1", new AppAssignRoleRequest("STAFF", "tenant-a", "org-other", "unit-a1")))
                .isInstanceOf(BadRequestException.class);
        verify(authServiceClient, never()).assignRole(anyString(), anyString(), any());
    }

    @Test
    void createUserFillsTheStoreParentsAndReturnsNames() {
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());
        when(authServiceClient.createUser(eq(AUTH), any())).thenReturn(ApiResponse.success(
                user("u9", assignment(9L, "STAFF", scope("tenant-a", "org-a", "unit-a1")))));

        AppAdminUserResponse created = service.createUser(AUTH, new AppCreateUserRequest(
                " new.staff ", "New@Example.com ", " New Staff ", "Temporary123!", "STAFF", null, null, "unit-a1"));

        verify(authServiceClient).createUser(AUTH, new AuthCreateUserClientRequest(
                "new.staff", "New@Example.com", "New Staff", "Temporary123!", "STAFF", "tenant-a", "org-a", "unit-a1"));
        assertThat(created.getAssignments()).singleElement()
                .satisfies(assignment -> assertThat(assignment.getScope().getOrganizationUnitName()).isEqualTo("Store A1"));
    }

    @Test
    void createUserRejectsAStoreFromAnotherOrganization() {
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());

        assertThatThrownBy(() -> service.createUser(AUTH, new AppCreateUserRequest(
                "x", "x@example.com", "X", "Temporary123!", "STAFF", "tenant-a", "org-other", "unit-a1")))
                .isInstanceOf(BadRequestException.class);
        verify(authServiceClient, never()).createUser(anyString(), any());
    }

    @Test
    void updateStatusForwardsTheStatus() {
        when(authServiceClient.updateUserStatus(eq(AUTH), eq("u1"), any())).thenReturn(ApiResponse.success(
                user("u1", assignment(1L, "STAFF", scope("tenant-a", "org-a", "unit-a1")))));
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());

        AppAdminUserResponse updated = service.updateStatus(AUTH, "u1", new AppUpdateUserStatusRequest("INACTIVE"));

        verify(authServiceClient).updateUserStatus(AUTH, "u1", new AuthUpdateUserStatusClientRequest("INACTIVE"));
        assertThat(updated.getId()).isEqualTo("u1");
    }

    @Test
    void listAssignmentsSkipsRevokedOnes() {
        when(authServiceClient.listRoleAssignments(AUTH, "u1")).thenReturn(ApiResponse.success(List.of(
                AuthRoleAssignmentClientResponse.builder().id(1L).roleCode("STAFF")
                        .tenantId("tenant-a").organizationId("org-a").organizationUnitId("unit-a1").active(false).build(),
                AuthRoleAssignmentClientResponse.builder().id(2L).roleCode("ORG_ADMIN")
                        .tenantId("tenant-a").organizationId("org-a").active(true).build())));
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());

        List<AppAdminUserResponse.Assignment> assignments = service.listAssignments(AUTH, "u1");

        assertThat(assignments).singleElement().satisfies(assignment -> {
            assertThat(assignment.getAssignmentId()).isEqualTo(2L);
            assertThat(assignment.getScope().getOrganizationName()).isEqualTo("Org A");
        });
    }

    private static PageResponse<AuthScopedUserClientResponse> page(AuthScopedUserClientResponse... users) {
        return PageResponse.of(List.of(users), 1, 10, users.length);
    }

    private static AuthScopedUserClientResponse user(String id, AuthUserScopesClientResponse.Assignment... assignments) {
        return AuthScopedUserClientResponse.builder()
                .id(id)
                .username(id)
                .email(id + "@example.com")
                .status("ACTIVE")
                .assignments(List.of(assignments))
                .build();
    }

    private static AuthUserScopesClientResponse.Assignment assignment(Long id, String roleCode, ScopeClientResponse scope) {
        return AuthUserScopesClientResponse.Assignment.builder().assignmentId(id).roleCode(roleCode).scope(scope).build();
    }

    private static ScopeClientResponse scope(String tenantId, String organizationId, String unitId) {
        return ScopeClientResponse.builder()
                .tenantId(tenantId)
                .organizationId(organizationId)
                .organizationUnitId(unitId)
                .build();
    }

    private static ScopeDirectoryClientResponse directory() {
        return ScopeDirectoryClientResponse.builder()
                .tenants(List.of(entry("tenant-a", "Tenant A", "tenant-a", null)))
                .organizations(List.of(entry("org-a", "Org A", "tenant-a", "org-a")))
                .organizationUnits(List.of(
                        entry("unit-a1", "Store A1", "tenant-a", "org-a"),
                        entry("unit-a2", "Store A2", "tenant-a", "org-a")))
                .build();
    }

    private static ScopeDirectoryEntryClientResponse entry(String id, String name, String tenantId, String organizationId) {
        return ScopeDirectoryEntryClientResponse.builder()
                .id(id)
                .name(name)
                .tenantId(tenantId)
                .organizationId(organizationId)
                .status("ACTIVE")
                .build();
    }
}
