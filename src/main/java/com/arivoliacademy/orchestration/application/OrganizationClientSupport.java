package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.orchestration.client.OrganizationServiceClient;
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
import com.arivoliacademy.orchestration.config.OrchestrationDebugProperties;
import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrganizationClientSupport {

    private static final Logger log = LoggerFactory.getLogger(OrganizationClientSupport.class);
    private static final String SERVICE_NAME = "Organization service";

    private final OrganizationServiceClient organizationServiceClient;
    private final OrchestrationDebugProperties debugProperties;

    public ScopeDirectoryClientResponse lookupScopeDirectory(
            String authorization, ScopeDirectoryLookupClientRequest request
    ) {
        logDebugCall("lookupScopeDirectory");
        return requireData(organizationServiceClient.lookupScopeDirectory(authorization, request));
    }

    public TenantClientResponse createTenant(String authorization, CreateTenantClientRequest request) {
        logDebugCall("createTenant");
        return requireData(organizationServiceClient.createTenant(authorization, request));
    }

    public TenantClientResponse getTenant(String authorization, String id) {
        logDebugCall("getTenant");
        return requireData(organizationServiceClient.getTenant(authorization, id));
    }

    public PageResponse<TenantClientResponse> listTenants(
            String authorization, String tenantCode, String status, String search, int page, int size
    ) {
        logDebugCall("listTenants");
        return requireData(organizationServiceClient.listTenants(
                authorization, tenantCode, status, search, page, size
        ));
    }

    public TenantClientResponse updateTenant(String authorization, String id, UpdateTenantClientRequest request) {
        logDebugCall("updateTenant");
        return requireData(organizationServiceClient.updateTenant(authorization, id, request));
    }

    public TenantClientResponse patchTenantStatus(
            String authorization, String id, PatchTenantStatusClientRequest request
    ) {
        logDebugCall("patchTenantStatus");
        return requireData(organizationServiceClient.patchTenantStatus(authorization, id, request));
    }

    public List<BusinessDomainClientResponse> listBusinessDomains(String authorization) {
        logDebugCall("listBusinessDomains");
        return requireData(organizationServiceClient.listBusinessDomains(authorization));
    }

    public List<NodeTypeClientResponse> listNodeTypes(String authorization) {
        logDebugCall("listNodeTypes");
        return requireData(organizationServiceClient.listNodeTypes(authorization));
    }

    public TenantConfigurationClientResponse getTenantConfiguration(String authorization, String tenantId) {
        logDebugCall("getTenantConfiguration");
        return requireData(organizationServiceClient.getTenantConfiguration(authorization, tenantId));
    }

    public TenantConfigurationClientResponse updateTenantConfiguration(
            String authorization, String tenantId, UpdateTenantConfigurationClientRequest request
    ) {
        logDebugCall("updateTenantConfiguration");
        return requireData(organizationServiceClient.updateTenantConfiguration(authorization, tenantId, request));
    }

    public TenantApplicationClientResponse createTenantApplication(
            String authorization, CreateTenantApplicationClientRequest request
    ) {
        logDebugCall("createTenantApplication");
        return requireData(organizationServiceClient.createTenantApplication(authorization, request));
    }

    public TenantApplicationClientResponse getTenantApplication(String authorization, String id) {
        logDebugCall("getTenantApplication");
        return requireData(organizationServiceClient.getTenantApplication(authorization, id));
    }

    public PageResponse<TenantApplicationClientResponse> listTenantApplications(
            String authorization, String tenantId, String applicationCode, int page, int size
    ) {
        logDebugCall("listTenantApplications");
        return requireData(organizationServiceClient.listTenantApplications(
                authorization, tenantId, applicationCode, page, size
        ));
    }

    public TenantApplicationClientResponse patchTenantApplicationStatus(
            String authorization, String id, PatchTenantApplicationStatusClientRequest request
    ) {
        logDebugCall("patchTenantApplicationStatus");
        return requireData(organizationServiceClient.patchTenantApplicationStatus(authorization, id, request));
    }

    public List<TenantApplicationClientResponse> listApplicationsByTenant(String authorization, String tenantId) {
        logDebugCall("listApplicationsByTenant");
        return requireData(organizationServiceClient.listApplicationsByTenant(authorization, tenantId));
    }

    public List<String> listEnabledApplicationCodes(String authorization, String tenantId) {
        logDebugCall("listEnabledApplicationCodes");
        return requireData(organizationServiceClient.listEnabledApplicationCodes(authorization, tenantId));
    }

    public OrganizationClientResponse createOrganization(
            String authorization, CreateOrganizationClientRequest request
    ) {
        logDebugCall("createOrganization");
        return requireData(organizationServiceClient.createOrganization(authorization, request));
    }

    public OrganizationClientResponse getOrganization(String authorization, String id, String tenantId) {
        logDebugCall("getOrganization");
        return requireData(organizationServiceClient.getOrganization(authorization, id, tenantId));
    }

    public PageResponse<OrganizationClientResponse> listOrganizations(
            String authorization, String tenantId, String status, String search, int page, int size
    ) {
        logDebugCall("listOrganizations");
        return requireData(organizationServiceClient.listOrganizations(
                authorization, tenantId, status, search, page, size
        ));
    }

    public OrganizationClientResponse updateOrganization(
            String authorization, String id, UpdateOrganizationClientRequest request
    ) {
        logDebugCall("updateOrganization");
        return requireData(organizationServiceClient.updateOrganization(authorization, id, request));
    }

    public OrganizationClientResponse patchOrganizationStatus(
            String authorization, String id, PatchOrganizationStatusClientRequest request
    ) {
        logDebugCall("patchOrganizationStatus");
        return requireData(organizationServiceClient.patchOrganizationStatus(authorization, id, request));
    }

    public List<OrganizationClientResponse> listOrganizationsByTenant(String authorization, String tenantId) {
        logDebugCall("listOrganizationsByTenant");
        return requireData(organizationServiceClient.listOrganizationsByTenant(authorization, tenantId));
    }

    public OrganizationUnitClientResponse createOrganizationUnit(
            String authorization, CreateOrganizationUnitClientRequest request
    ) {
        logDebugCall("createOrganizationUnit");
        return requireData(organizationServiceClient.createOrganizationUnit(authorization, request));
    }

    public OrganizationUnitClientResponse getOrganizationUnit(String authorization, String id) {
        logDebugCall("getOrganizationUnit");
        return requireData(organizationServiceClient.getOrganizationUnit(authorization, id));
    }

    public PageResponse<OrganizationUnitClientResponse> listOrganizationUnits(
            String authorization, String organizationId, String tenantId, int page, int size
    ) {
        logDebugCall("listOrganizationUnits");
        return requireData(organizationServiceClient.listOrganizationUnits(
                authorization, organizationId, tenantId, page, size
        ));
    }

    public OrganizationUnitClientResponse updateOrganizationUnit(
            String authorization, String id, UpdateOrganizationUnitClientRequest request
    ) {
        logDebugCall("updateOrganizationUnit");
        return requireData(organizationServiceClient.updateOrganizationUnit(authorization, id, request));
    }

    public List<OrganizationUnitClientResponse> listUnitsByOrganization(
            String authorization, String organizationId
    ) {
        logDebugCall("listUnitsByOrganization");
        return requireData(organizationServiceClient.listUnitsByOrganization(authorization, organizationId));
    }

    public List<OrganizationUnitTreeClientResponse> getOrganizationUnitTree(
            String authorization, String organizationId
    ) {
        logDebugCall("getOrganizationUnitTree");
        return requireData(organizationServiceClient.getOrganizationUnitTree(authorization, organizationId));
    }

    public OrganizationMemberClientResponse createOrganizationMember(
            String authorization, CreateOrganizationMemberClientRequest request
    ) {
        logDebugCall("createOrganizationMember");
        return requireData(organizationServiceClient.createOrganizationMember(authorization, request));
    }

    public OrganizationMemberClientResponse getOrganizationMember(String authorization, String id) {
        logDebugCall("getOrganizationMember");
        return requireData(organizationServiceClient.getOrganizationMember(authorization, id));
    }

    public PageResponse<OrganizationMemberClientResponse> listOrganizationMembers(
            String authorization, String organizationId, String userId, String tenantId, int page, int size
    ) {
        logDebugCall("listOrganizationMembers");
        return requireData(organizationServiceClient.listOrganizationMembers(
                authorization, organizationId, userId, tenantId, page, size
        ));
    }

    public OrganizationMemberClientResponse updateOrganizationMember(
            String authorization, String id, UpdateOrganizationMemberClientRequest request
    ) {
        logDebugCall("updateOrganizationMember");
        return requireData(organizationServiceClient.updateOrganizationMember(authorization, id, request));
    }

    public List<OrganizationMemberClientResponse> listMembersByOrganization(
            String authorization, String organizationId
    ) {
        logDebugCall("listMembersByOrganization");
        return requireData(organizationServiceClient.listMembersByOrganization(authorization, organizationId));
    }

    public List<OrganizationMemberClientResponse> listMembershipsByUser(String authorization, String userId) {
        logDebugCall("listMembershipsByUser");
        return requireData(organizationServiceClient.listMembershipsByUser(authorization, userId));
    }

    public LocationClientResponse createLocation(String authorization, CreateLocationClientRequest request) {
        logDebugCall("createLocation");
        return requireData(organizationServiceClient.createLocation(authorization, request));
    }

    public LocationClientResponse getLocation(String authorization, String id) {
        logDebugCall("getLocation");
        return requireData(organizationServiceClient.getLocation(authorization, id));
    }

    public PageResponse<LocationClientResponse> listLocations(
            String authorization, String organizationId, String tenantId, int page, int size
    ) {
        logDebugCall("listLocations");
        return requireData(organizationServiceClient.listLocations(
                authorization, organizationId, tenantId, page, size
        ));
    }

    public LocationClientResponse updateLocation(
            String authorization, String id, UpdateLocationClientRequest request
    ) {
        logDebugCall("updateLocation");
        return requireData(organizationServiceClient.updateLocation(authorization, id, request));
    }

    public List<LocationClientResponse> listLocationsByOrganization(
            String authorization, String organizationId
    ) {
        logDebugCall("listLocationsByOrganization");
        return requireData(organizationServiceClient.listLocationsByOrganization(authorization, organizationId));
    }

    private <T> T requireData(ApiResponse<T> response) {
        if (response == null || !response.success() || response.data() == null) {
            throw new DownstreamServiceUnavailableException(SERVICE_NAME);
        }
        return response.data();
    }

    public RuntimeException mapFeignException(FeignException ex) {
        if (ex.status() <= 0 || ex.status() == 503 || ex.status() == 502 || ex.status() == 504) {
            return new DownstreamServiceUnavailableException(SERVICE_NAME);
        }
        throw ex;
    }

    private void logDebugCall(String operation) {
        if (debugProperties.isDownstream()) {
            log.debug("Calling organization service: {}", operation);
        }
    }
}
