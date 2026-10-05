package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.client.AuthServiceClient;
import com.arivoliacademy.orchestration.client.OrganizationServiceClient;
import com.arivoliacademy.orchestration.client.UserServiceClient;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthenticatedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserDetailsClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserProfileClientResponse;
import com.arivoliacademy.orchestration.support.OrchestrationTestJwtSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AppControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthServiceClient authServiceClient;

    @MockBean
    private UserServiceClient userServiceClient;

    @MockBean
    private OrganizationServiceClient organizationServiceClient;

    @Test
    void meForwardsAuthorizationHeaderToDownstreamClients() throws Exception {
        String authUserId = OrchestrationTestJwtSupport.randomAuthUserId();
        String authorization = OrchestrationTestJwtSupport.bearerToken(authUserId);

        AuthenticatedUserClientResponse authUser = AuthenticatedUserClientResponse.builder()
                .userId(authUserId)
                .username("demo")
                .email("demo@example.com")
                .displayName("Demo User")
                .roles(Set.of("USER"))
                .permissions(Set.of("USER_PROFILE_VIEW"))
                .build();

        UserDetailsClientResponse details = UserDetailsClientResponse.builder()
                .profile(UserProfileClientResponse.builder()
                        .authUserId(authUserId)
                        .displayName("Demo User")
                        .build())
                .build();

        when(authServiceClient.me(authorization)).thenReturn(ApiResponse.success(authUser));
        when(userServiceClient.getMe(authorization)).thenReturn(ApiResponse.success(details));

        mockMvc.perform(get("/v1/me").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.profileAvailable").value(true));

        verify(authServiceClient).me(eq(authorization));
        verify(userServiceClient).getMe(eq(authorization));
    }

    @Test
    void signinReturnsCombinedResponse() throws Exception {
        String authUserId = OrchestrationTestJwtSupport.randomAuthUserId();
        String accessToken = OrchestrationTestJwtSupport.accessToken(authUserId);

        AuthTokenClientResponse token = AuthTokenClientResponse.builder()
                .accessToken(accessToken)
                .refreshToken("refresh-token")
                .tokenType("Bearer")
                .expiresIn(3600)
                .user(AuthenticatedUserClientResponse.builder()
                        .userId(authUserId)
                        .displayName("Demo User")
                        .build())
                .build();

        when(authServiceClient.signin(org.mockito.ArgumentMatchers.any()))
                .thenReturn(ApiResponse.success(token));
        when(userServiceClient.getMe("Bearer " + accessToken))
                .thenReturn(ApiResponse.success(UserDetailsClientResponse.builder().build()));

        mockMvc.perform(postJson("/v1/signin", """
                {
                  "usernameOrEmail": "demo@example.com",
                  "password": "password123"
                }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.onboardingRequired").value(true));
    }

    private org.springframework.test.web.servlet.RequestBuilder postJson(String url, String body) {
        return org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
    }
}
