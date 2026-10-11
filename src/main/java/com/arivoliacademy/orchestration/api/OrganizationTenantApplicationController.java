package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.OrganizationClientSupport;
import com.arivoliacademy.orchestration.application.TenantApplicationGate;
import com.arivoliacademy.orchestration.client.dto.organization.CreateTenantApplicationClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.PatchTenantApplicationStatusClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.TenantApplicationClientResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/organization/v1/tenant-applications")
@RequiredArgsConstructor
public class OrganizationTenantApplicationController {

    private final OrganizationClientSupport organizationClientSupport;
    private final AuthorizationSupport authorizationSupport;
    private final TenantApplicationGate tenantApplicationGate;

    @PostMapping
    public ResponseEntity<ApiResponse<TenantApplicationClientResponse>> create(
            HttpServletRequest request,
            @Valid @RequestBody CreateTenantApplicationClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        TenantApplicationClientResponse created = organizationClientSupport.createTenantApplication(authorization, body);
        tenantApplicationGate.evict(created.getTenantId());
        return ApiResponseHelper.created(created);
    }

    @GetMapping("/{id}")
    public ApiResponse<TenantApplicationClientResponse> get(HttpServletRequest request, @PathVariable String id) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.getTenantApplication(authorization, id));
    }

    @GetMapping
    public ApiResponse<PageResponse<TenantApplicationClientResponse>> list(
            HttpServletRequest request,
            @RequestParam(required = false) String tenantId,
            @RequestParam(required = false) String applicationCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listTenantApplications(
                authorization, tenantId, applicationCode, page, size
        ));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<TenantApplicationClientResponse> patchStatus(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody PatchTenantApplicationStatusClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        TenantApplicationClientResponse updated = organizationClientSupport.patchTenantApplicationStatus(
                authorization, id, body
        );
        tenantApplicationGate.evict(updated.getTenantId());
        return ApiResponse.success(updated);
    }
}
