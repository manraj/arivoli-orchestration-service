package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.OrganizationClientSupport;
import com.arivoliacademy.orchestration.client.dto.organization.CreateOrganizationMemberClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.OrganizationMemberClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.UpdateOrganizationMemberClientRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrganizationMemberFacadeController {

    private final OrganizationClientSupport organizationClientSupport;
    private final AuthorizationSupport authorizationSupport;

    @PostMapping("/organization/v1/organization-members")
    public ResponseEntity<ApiResponse<OrganizationMemberClientResponse>> create(
            HttpServletRequest request,
            @Valid @RequestBody CreateOrganizationMemberClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponseHelper.created(organizationClientSupport.createOrganizationMember(authorization, body));
    }

    @GetMapping("/organization/v1/organization-members/{id}")
    public ApiResponse<OrganizationMemberClientResponse> get(HttpServletRequest request, @PathVariable String id) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.getOrganizationMember(authorization, id));
    }

    @GetMapping("/organization/v1/organization-members")
    public ApiResponse<PageResponse<OrganizationMemberClientResponse>> list(
            HttpServletRequest request,
            @RequestParam(required = false) String organizationId,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listOrganizationMembers(
                authorization, organizationId, userId, tenantId, page, size
        ));
    }

    @PutMapping("/organization/v1/organization-members/{id}")
    public ApiResponse<OrganizationMemberClientResponse> update(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody UpdateOrganizationMemberClientRequest body
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.updateOrganizationMember(authorization, id, body));
    }

    @GetMapping("/organization/v1/users/{userId}/organization-memberships")
    public ApiResponse<List<OrganizationMemberClientResponse>> listByUser(
            HttpServletRequest request,
            @PathVariable String userId
    ) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listMembershipsByUser(authorization, userId));
    }
}
