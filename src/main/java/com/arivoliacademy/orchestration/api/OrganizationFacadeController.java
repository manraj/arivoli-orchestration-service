package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.OrganizationClientSupport;
import com.arivoliacademy.orchestration.client.dto.organization.CreateOrganizationClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.LocationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationMemberClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationUnitClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationUnitTreeClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.PatchOrganizationStatusClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateOrganizationClientRequest;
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
@RequestMapping("/organization/v1/organizations")
@RequiredArgsConstructor
public class OrganizationFacadeController {

    private final OrganizationClientSupport organizationClientSupport;
    private final AuthorizationSupport authorizationSupport;

    @PostMapping
    public ResponseEntity<ApiResponse<OrganizationClientResponse>> create(
            HttpServletRequest request,
            @Valid @RequestBody CreateOrganizationClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponseHelper.created(organizationClientSupport.createOrganization(authorization, body));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrganizationClientResponse> get(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestParam(required = false) String tenantId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.getOrganization(authorization, id, tenantId));
    }

    @GetMapping
    public ApiResponse<PageResponse<OrganizationClientResponse>> list(
            HttpServletRequest request,
            @RequestParam(required = false) String tenantId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listOrganizations(
                authorization, tenantId, status, search, page, size
        ));
    }

    @PutMapping("/{id}")
    public ApiResponse<OrganizationClientResponse> update(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody UpdateOrganizationClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.updateOrganization(authorization, id, body));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<OrganizationClientResponse> patchStatus(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody PatchOrganizationStatusClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.patchOrganizationStatus(authorization, id, body));
    }

    @GetMapping("/{organizationId}/units")
    public ApiResponse<List<OrganizationUnitClientResponse>> listUnits(
            HttpServletRequest request,
            @PathVariable String organizationId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listUnitsByOrganization(
                authorization, organizationId
        ));
    }

    @GetMapping("/{organizationId}/units/tree")
    public ApiResponse<List<OrganizationUnitTreeClientResponse>> unitTree(
            HttpServletRequest request,
            @PathVariable String organizationId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.getOrganizationUnitTree(
                authorization, organizationId
        ));
    }

    @GetMapping("/{organizationId}/members")
    public ApiResponse<List<OrganizationMemberClientResponse>> listMembers(
            HttpServletRequest request,
            @PathVariable String organizationId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listMembersByOrganization(
                authorization, organizationId
        ));
    }

    @GetMapping("/{organizationId}/locations")
    public ApiResponse<List<LocationClientResponse>> listLocations(
            HttpServletRequest request,
            @PathVariable String organizationId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listLocationsByOrganization(
                authorization, organizationId
        ));
    }
}
