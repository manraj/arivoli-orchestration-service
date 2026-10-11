package com.arivoliacademy.orchestration.client;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.orchestration.client.dto.organization.BusinessDomainClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.CreateLocationClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.CreateOrganizationClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.CreateOrganizationMemberClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.CreateOrganizationUnitClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.CreateTenantApplicationClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.CreateTenantClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.LocationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.NodeTypeClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationMemberClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationUnitClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationUnitTreeClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.PatchOrganizationStatusClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.PatchTenantApplicationStatusClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.PatchTenantStatusClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryLookupClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.TenantApplicationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.TenantClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.TenantConfigurationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateLocationClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateOrganizationClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateOrganizationMemberClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateOrganizationUnitClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateTenantClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateTenantConfigurationClientRequest;
import com.arivoliacademy.orchestration.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "organizationServiceClient",
        url = "${services.organization.base-url}",
        configuration = FeignClientConfiguration.class
)
public interface OrganizationServiceClient {

    // --- Scope directory (names and parents of access levels) ---

    @PostMapping("/api/organization/v1/scope-directory/lookup")
    ApiResponse<ScopeDirectoryClientResponse> lookupScopeDirectory(
            @RequestHeader("Authorization") String authorization,
            @RequestBody ScopeDirectoryLookupClientRequest request
    );

    // --- Tenants ---

    @PostMapping("/api/organization/v1/tenants")
    ApiResponse<TenantClientResponse> createTenant(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateTenantClientRequest request
    );

    @GetMapping("/api/organization/v1/tenants/{id}")
    ApiResponse<TenantClientResponse> getTenant(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id
    );

    @GetMapping("/api/organization/v1/tenants")
    ApiResponse<PageResponse<TenantClientResponse>> listTenants(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "tenantCode", required = false) String tenantCode,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    @PutMapping("/api/organization/v1/tenants/{id}")
    ApiResponse<TenantClientResponse> updateTenant(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id,
            @RequestBody UpdateTenantClientRequest request
    );

    @PatchMapping("/api/organization/v1/tenants/{id}/status")
    ApiResponse<TenantClientResponse> patchTenantStatus(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id,
            @RequestBody PatchTenantStatusClientRequest request
    );

    // --- Business domains and node types (D-10) ---

    @GetMapping("/api/organization/v1/business-domains")
    ApiResponse<List<BusinessDomainClientResponse>> listBusinessDomains(
            @RequestHeader("Authorization") String authorization
    );

    @GetMapping("/api/organization/v1/node-types")
    ApiResponse<List<NodeTypeClientResponse>> listNodeTypes(
            @RequestHeader("Authorization") String authorization
    );

    @GetMapping("/api/organization/v1/tenants/{tenantId}/node-types")
    ApiResponse<TenantConfigurationClientResponse> getTenantConfiguration(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("tenantId") String tenantId
    );

    @PutMapping("/api/organization/v1/tenants/{tenantId}/node-types")
    ApiResponse<TenantConfigurationClientResponse> updateTenantConfiguration(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("tenantId") String tenantId,
            @RequestBody UpdateTenantConfigurationClientRequest request
    );

    // --- Tenant applications ---

    @PostMapping("/api/organization/v1/tenant-applications")
    ApiResponse<TenantApplicationClientResponse> createTenantApplication(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateTenantApplicationClientRequest request
    );

    @GetMapping("/api/organization/v1/tenant-applications/{id}")
    ApiResponse<TenantApplicationClientResponse> getTenantApplication(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id
    );

    @GetMapping("/api/organization/v1/tenant-applications")
    ApiResponse<PageResponse<TenantApplicationClientResponse>> listTenantApplications(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "tenantId", required = false) String tenantId,
            @RequestParam(value = "applicationCode", required = false) String applicationCode,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    @PatchMapping("/api/organization/v1/tenant-applications/{id}/status")
    ApiResponse<TenantApplicationClientResponse> patchTenantApplicationStatus(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id,
            @RequestBody PatchTenantApplicationStatusClientRequest request
    );

    @GetMapping("/api/organization/v1/tenants/{tenantId}/applications")
    ApiResponse<List<TenantApplicationClientResponse>> listApplicationsByTenant(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("tenantId") String tenantId
    );

    @GetMapping("/api/organization/v1/tenants/{tenantId}/applications/enabled")
    ApiResponse<List<String>> listEnabledApplicationCodes(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("tenantId") String tenantId
    );

    // --- Organizations ---

    @PostMapping("/api/organization/v1/organizations")
    ApiResponse<OrganizationClientResponse> createOrganization(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateOrganizationClientRequest request
    );

    @GetMapping("/api/organization/v1/organizations/{id}")
    ApiResponse<OrganizationClientResponse> getOrganization(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id,
            @RequestParam(value = "tenantId", required = false) String tenantId
    );

    @GetMapping("/api/organization/v1/organizations")
    ApiResponse<PageResponse<OrganizationClientResponse>> listOrganizations(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "tenantId", required = false) String tenantId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    @PutMapping("/api/organization/v1/organizations/{id}")
    ApiResponse<OrganizationClientResponse> updateOrganization(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id,
            @RequestBody UpdateOrganizationClientRequest request
    );

    @PatchMapping("/api/organization/v1/organizations/{id}/status")
    ApiResponse<OrganizationClientResponse> patchOrganizationStatus(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id,
            @RequestBody PatchOrganizationStatusClientRequest request
    );

    @GetMapping("/api/organization/v1/tenants/{tenantId}/organizations")
    ApiResponse<List<OrganizationClientResponse>> listOrganizationsByTenant(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("tenantId") String tenantId
    );

    // --- Organization units ---

    @PostMapping("/api/organization/v1/organization-units")
    ApiResponse<OrganizationUnitClientResponse> createOrganizationUnit(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateOrganizationUnitClientRequest request
    );

    @GetMapping("/api/organization/v1/organization-units/{id}")
    ApiResponse<OrganizationUnitClientResponse> getOrganizationUnit(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id
    );

    @GetMapping("/api/organization/v1/organization-units")
    ApiResponse<PageResponse<OrganizationUnitClientResponse>> listOrganizationUnits(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "organizationId", required = false) String organizationId,
            @RequestParam(value = "tenantId", required = false) String tenantId,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    @PutMapping("/api/organization/v1/organization-units/{id}")
    ApiResponse<OrganizationUnitClientResponse> updateOrganizationUnit(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id,
            @RequestBody UpdateOrganizationUnitClientRequest request
    );

    @GetMapping("/api/organization/v1/organizations/{organizationId}/units")
    ApiResponse<List<OrganizationUnitClientResponse>> listUnitsByOrganization(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("organizationId") String organizationId
    );

    @GetMapping("/api/organization/v1/organizations/{organizationId}/units/tree")
    ApiResponse<List<OrganizationUnitTreeClientResponse>> getOrganizationUnitTree(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("organizationId") String organizationId
    );

    // --- Organization members ---

    @PostMapping("/api/organization/v1/organization-members")
    ApiResponse<OrganizationMemberClientResponse> createOrganizationMember(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateOrganizationMemberClientRequest request
    );

    @GetMapping("/api/organization/v1/organization-members/{id}")
    ApiResponse<OrganizationMemberClientResponse> getOrganizationMember(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id
    );

    @GetMapping("/api/organization/v1/organization-members")
    ApiResponse<PageResponse<OrganizationMemberClientResponse>> listOrganizationMembers(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "organizationId", required = false) String organizationId,
            @RequestParam(value = "userId", required = false) String userId,
            @RequestParam(value = "tenantId", required = false) String tenantId,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    @PutMapping("/api/organization/v1/organization-members/{id}")
    ApiResponse<OrganizationMemberClientResponse> updateOrganizationMember(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id,
            @RequestBody UpdateOrganizationMemberClientRequest request
    );

    @GetMapping("/api/organization/v1/organizations/{organizationId}/members")
    ApiResponse<List<OrganizationMemberClientResponse>> listMembersByOrganization(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("organizationId") String organizationId
    );

    @GetMapping("/api/organization/v1/users/{userId}/organization-memberships")
    ApiResponse<List<OrganizationMemberClientResponse>> listMembershipsByUser(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("userId") String userId
    );

    // --- Locations ---

    @PostMapping("/api/organization/v1/locations")
    ApiResponse<LocationClientResponse> createLocation(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateLocationClientRequest request
    );

    @GetMapping("/api/organization/v1/locations/{id}")
    ApiResponse<LocationClientResponse> getLocation(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id
    );

    @GetMapping("/api/organization/v1/locations")
    ApiResponse<PageResponse<LocationClientResponse>> listLocations(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "organizationId", required = false) String organizationId,
            @RequestParam(value = "tenantId", required = false) String tenantId,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );

    @PutMapping("/api/organization/v1/locations/{id}")
    ApiResponse<LocationClientResponse> updateLocation(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id,
            @RequestBody UpdateLocationClientRequest request
    );

    @GetMapping("/api/organization/v1/organizations/{organizationId}/locations")
    ApiResponse<List<LocationClientResponse>> listLocationsByOrganization(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("organizationId") String organizationId
    );
}
