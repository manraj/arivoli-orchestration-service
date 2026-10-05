package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.orchestration.client.AuthServiceClient;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSwitchScopeClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthUserScopesClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.ScopeClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryEntryClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppSwitchScopeRequest;
import com.arivoliacademy.orchestration.dto.response.AppScopeOptionsResponse;
import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;
import com.arivoliacademy.orchestration.mapper.OrchestrationMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;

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

class AccessScopeServiceTest {

    private static final String AUTH = "Bearer token";

    private final AuthServiceClient authServiceClient = mock(AuthServiceClient.class);
    private final OrganizationClientSupport organizationClientSupport = mock(OrganizationClientSupport.class);
    private final AccessScopeService service = new AccessScopeService(
            new AuthClientSupport(authServiceClient),
            organizationClientSupport,
            Mappers.getMapper(OrchestrationMapper.class)
    );

    @Test
    void listScopesGroupsRolesByLevelWithNames() {
        when(authServiceClient.myScopes(AUTH)).thenReturn(ApiResponse.success(AuthUserScopesClientResponse.builder()
                .active(scope("tenant-a", null, null))
                .assignments(List.of(
                        assignment("USER", scope(null, null, null)),
                        assignment("TENANT_ADMIN", scope("tenant-a", null, null)),
                        assignment("ECOM_ADMIN", scope("tenant-a", null, null)),
                        assignment("STAFF", scope("tenant-b", "org-b", "unit-b"))))
                .build()));
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());

        AppScopeOptionsResponse options = service.listScopes(AUTH);

        assertThat(options.getActive().getLevel()).isEqualTo("TENANT");
        assertThat(options.getActive().getTenantName()).isEqualTo("Tenant A");
        assertThat(options.getEntries()).hasSize(2);
        assertThat(options.getEntries().get(0).getRoles()).containsExactly("TENANT_ADMIN", "ECOM_ADMIN");
        AppScopeOptionsResponse.Entry store = options.getEntries().get(1);
        assertThat(store.getScope().getLevel()).isEqualTo("ORGANIZATION_UNIT");
        assertThat(store.getScope().getOrganizationName()).isEqualTo("Org B");
        assertThat(store.getScope().getOrganizationUnitName()).isEqualTo("Store B");
        assertThat(store.getRoles()).containsExactly("STAFF");
    }

    @Test
    void customerOnlyHasPlatformLevel() {
        when(authServiceClient.myScopes(AUTH)).thenReturn(ApiResponse.success(AuthUserScopesClientResponse.builder()
                .active(scope(null, null, null))
                .assignments(List.of(assignment("USER", scope(null, null, null))))
                .build()));

        AppScopeOptionsResponse options = service.listScopes(AUTH);

        assertThat(options.getEntries()).singleElement().satisfies(entry -> {
            assertThat(entry.getScope().getLevel()).isEqualTo("PLATFORM");
            assertThat(entry.getRoles()).containsExactly("USER");
        });
        verify(organizationClientSupport, never()).lookupScopeDirectory(anyString(), any());
    }

    @Test
    void namesAreOptionalWhenOrganizationServiceIsDown() {
        when(authServiceClient.myScopes(AUTH)).thenReturn(ApiResponse.success(AuthUserScopesClientResponse.builder()
                .active(scope("tenant-a", null, null))
                .assignments(List.of(assignment("TENANT_ADMIN", scope("tenant-a", null, null))))
                .build()));
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any()))
                .thenThrow(new DownstreamServiceUnavailableException("Organization service"));

        AppScopeOptionsResponse options = service.listScopes(AUTH);

        assertThat(options.getActive().getTenantId()).isEqualTo("tenant-a");
        assertThat(options.getActive().getTenantName()).isNull();
        assertThat(options.getEntries()).hasSize(1);
    }

    @Test
    void switchFillsParentsFromTheUnit() {
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());
        when(authServiceClient.switchScope(eq(AUTH), any())).thenReturn(ApiResponse.success(token()));

        service.switchScope(AUTH, "refresh-1", new AppSwitchScopeRequest(null, null, "unit-b"));

        ArgumentCaptor<AuthSwitchScopeClientRequest> captor = ArgumentCaptor.forClass(AuthSwitchScopeClientRequest.class);
        verify(authServiceClient).switchScope(eq(AUTH), captor.capture());
        assertThat(captor.getValue()).isEqualTo(
                new AuthSwitchScopeClientRequest("tenant-b", "org-b", "unit-b", "refresh-1"));
    }

    @Test
    void switchRejectsUnitFromAnotherTenant() {
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());

        assertThatThrownBy(() -> service.switchScope(AUTH, "refresh-1",
                new AppSwitchScopeRequest("tenant-a", null, "unit-b")))
                .isInstanceOf(BadRequestException.class);
        verify(authServiceClient, never()).switchScope(anyString(), any());
    }

    @Test
    void switchRejectsUnknownOrganization() {
        when(organizationClientSupport.lookupScopeDirectory(eq(AUTH), any())).thenReturn(directory());

        assertThatThrownBy(() -> service.switchScope(AUTH, "refresh-1",
                new AppSwitchScopeRequest("tenant-a", "missing-org", null)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Organization not found");
    }

    @Test
    void switchToPlatformSkipsHierarchyLookup() {
        when(authServiceClient.switchScope(eq(AUTH), any())).thenReturn(ApiResponse.success(token()));

        service.switchScope(AUTH, "refresh-1", new AppSwitchScopeRequest(" ", null, null));

        verify(organizationClientSupport, never()).lookupScopeDirectory(anyString(), any());
        verify(authServiceClient).switchScope(AUTH, new AuthSwitchScopeClientRequest(null, null, null, "refresh-1"));
    }

    private static ScopeClientResponse scope(String tenantId, String organizationId, String unitId) {
        return ScopeClientResponse.builder()
                .tenantId(tenantId)
                .organizationId(organizationId)
                .organizationUnitId(unitId)
                .build();
    }

    private static AuthUserScopesClientResponse.Assignment assignment(String roleCode, ScopeClientResponse scope) {
        return AuthUserScopesClientResponse.Assignment.builder().roleCode(roleCode).scope(scope).build();
    }

    private static ScopeDirectoryClientResponse directory() {
        return ScopeDirectoryClientResponse.builder()
                .tenants(List.of(entry("tenant-a", "Tenant A", "tenant-a", null),
                        entry("tenant-b", "Tenant B", "tenant-b", null)))
                .organizations(List.of(entry("org-b", "Org B", "tenant-b", "org-b")))
                .organizationUnits(List.of(entry("unit-b", "Store B", "tenant-b", "org-b")))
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

    private static AuthTokenClientResponse token() {
        return AuthTokenClientResponse.builder().accessToken("new-access").refreshToken("new-refresh").build();
    }
}
