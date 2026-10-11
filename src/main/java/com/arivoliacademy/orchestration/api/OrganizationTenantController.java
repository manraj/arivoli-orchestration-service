package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.OrganizationClientSupport;
import com.arivoliacademy.orchestration.client.dto.organization.CreateTenantClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.PatchTenantStatusClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.TenantApplicationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.TenantClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.TenantConfigurationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateTenantClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateTenantConfigurationClientRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/organization/v1/tenants")
@RequiredArgsConstructor
public class OrganizationTenantController {

    private final OrganizationClientSupport organizationClientSupport;
    private final AuthorizationSupport authorizationSupport;

    @PostMapping
    public ResponseEntity<ApiResponse<TenantClientResponse>> create(
            HttpServletRequest request,
            @Valid @RequestBody CreateTenantClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponseHelper.created(organizationClientSupport.createTenant(authorization, body));
    }

    @GetMapping("/{id}")
    public ApiResponse<TenantClientResponse> get(HttpServletRequest request, @PathVariable String id) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.getTenant(authorization, id));
    }

    @GetMapping
    public ApiResponse<PageResponse<TenantClientResponse>> list(
            HttpServletRequest request,
            @RequestParam(required = false) String tenantCode,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listTenants(
                authorization, tenantCode, status, search, page, size
        ));
    }

    @PutMapping("/{id}")
    public ApiResponse<TenantClientResponse> update(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody UpdateTenantClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.updateTenant(authorization, id, body));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<TenantClientResponse> patchStatus(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody PatchTenantStatusClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.patchTenantStatus(authorization, id, body));
    }

    @GetMapping("/{tenantId}/applications")
    public ApiResponse<List<TenantApplicationClientResponse>> listApplications(
            HttpServletRequest request,
            @PathVariable String tenantId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listApplicationsByTenant(authorization, tenantId));
    }

    @GetMapping("/{tenantId}/node-types")
    public ApiResponse<TenantConfigurationClientResponse> getConfiguration(
            HttpServletRequest request,
            @PathVariable String tenantId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.getTenantConfiguration(authorization, tenantId));
    }

    @PutMapping("/{tenantId}/node-types")
    public ApiResponse<TenantConfigurationClientResponse> updateConfiguration(
            HttpServletRequest request,
            @PathVariable String tenantId,
            @Valid @RequestBody UpdateTenantConfigurationClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.updateTenantConfiguration(authorization, tenantId, body));
    }

    @GetMapping("/{tenantId}/organizations")
    public ApiResponse<List<OrganizationClientResponse>> listOrganizations(
            HttpServletRequest request,
            @PathVariable String tenantId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listOrganizationsByTenant(authorization, tenantId));
    }
}
