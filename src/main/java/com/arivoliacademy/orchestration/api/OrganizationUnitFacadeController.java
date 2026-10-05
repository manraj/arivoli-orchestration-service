package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.OrganizationClientSupport;
import com.arivoliacademy.orchestration.client.dto.organization.CreateOrganizationUnitClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationUnitClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateOrganizationUnitClientRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/organization/v1/organization-units")
@RequiredArgsConstructor
public class OrganizationUnitFacadeController {

    private final OrganizationClientSupport organizationClientSupport;
    private final AuthorizationSupport authorizationSupport;

    @PostMapping
    public ResponseEntity<ApiResponse<OrganizationUnitClientResponse>> create(
            HttpServletRequest request,
            @Valid @RequestBody CreateOrganizationUnitClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponseHelper.created(organizationClientSupport.createOrganizationUnit(authorization, body));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrganizationUnitClientResponse> get(HttpServletRequest request, @PathVariable String id) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.getOrganizationUnit(authorization, id));
    }

    @GetMapping
    public ApiResponse<PageResponse<OrganizationUnitClientResponse>> list(
            HttpServletRequest request,
            @RequestParam(required = false) String organizationId,
            @RequestParam(required = false) String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listOrganizationUnits(
                authorization, organizationId, tenantId, page, size
        ));
    }

    @PutMapping("/{id}")
    public ApiResponse<OrganizationUnitClientResponse> update(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody UpdateOrganizationUnitClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.updateOrganizationUnit(authorization, id, body));
    }
}
