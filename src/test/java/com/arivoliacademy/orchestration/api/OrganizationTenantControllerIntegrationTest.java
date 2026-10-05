package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.client.AuthServiceClient;
import com.arivoliacademy.orchestration.client.OrganizationServiceClient;
import com.arivoliacademy.orchestration.client.UserServiceClient;
import com.arivoliacademy.orchestration.client.dto.organization.CreateTenantClientRequest;
import com.arivoliacademy.orchestration.client.dto.organization.TenantClientResponse;
import com.arivoliacademy.orchestration.support.OrchestrationTestJwtSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrganizationTenantControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthServiceClient authServiceClient;

    @MockBean
    private UserServiceClient userServiceClient;

    @MockBean
    private OrganizationServiceClient organizationServiceClient;

    @Test
    void createTenantForwardsAuthorizationHeader() throws Exception {
        String authUserId = OrchestrationTestJwtSupport.randomAuthUserId();
        String authorization = OrchestrationTestJwtSupport.bearerToken(authUserId);

        TenantClientResponse tenant = TenantClientResponse.builder()
                .id("tenant-1")
                .tenantCode("ACME")
                .name("Acme Corp")
                .status("ACTIVE")
                .build();

        when(organizationServiceClient.createTenant(eq(authorization), org.mockito.ArgumentMatchers.any(CreateTenantClientRequest.class)))
                .thenReturn(ApiResponse.success(tenant));

        mockMvc.perform(post("/organization/v1/tenants")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantCode": "ACME",
                                  "name": "Acme Corp"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.tenantCode").value("ACME"));

        verify(organizationServiceClient).createTenant(
                eq(authorization),
                org.mockito.ArgumentMatchers.any(CreateTenantClientRequest.class)
        );
    }
}
