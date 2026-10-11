package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.application.AuthorizationSupport;
import com.arivoliacademy.orchestration.application.OrganizationClientSupport;
import com.arivoliacademy.orchestration.client.dto.organization.BusinessDomainClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.NodeTypeClientResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/organization/v1")
@RequiredArgsConstructor
public class OrganizationCatalogController {

    private final OrganizationClientSupport organizationClientSupport;
    private final AuthorizationSupport authorizationSupport;

    @GetMapping("/business-domains")
    public ApiResponse<List<BusinessDomainClientResponse>> listBusinessDomains(HttpServletRequest request) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listBusinessDomains(authorization));
    }

    @GetMapping("/node-types")
    public ApiResponse<List<NodeTypeClientResponse>> listNodeTypes(HttpServletRequest request) {
        String authorization = authorizationSupport.requireAuthorization(request);
        return ApiResponse.success(organizationClientSupport.listNodeTypes(authorization));
    }
}
