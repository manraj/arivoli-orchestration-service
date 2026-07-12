package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.client.AuthServiceClient;
import com.arivoliacademy.orchestration.client.UserServiceClient;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthenticatedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserDetailsClientResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthPublicControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthServiceClient authServiceClient;

    @MockBean
    private UserServiceClient userServiceClient;

    @Test
    void loginViaAuthFacade() throws Exception {
        AuthTokenClientResponse token = AuthTokenClientResponse.builder()
                .accessToken("access-token")
                .refreshToken("refresh-token")
                .tokenType("Bearer")
                .expiresIn(3600)
                .user(AuthenticatedUserClientResponse.builder()
                        .userId("user-id")
                        .displayName("Demo User")
                        .build())
                .build();

        when(authServiceClient.signin(any())).thenReturn(ApiResponse.success(token));
        when(userServiceClient.getMe(any())).thenReturn(ApiResponse.success(UserDetailsClientResponse.builder().build()));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "usernameOrEmail": "demo@example.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.authenticated").value(true))
                .andExpect(cookie().exists("ARIVOLI_ACCESS_TOKEN"))
                .andExpect(cookie().httpOnly("ARIVOLI_ACCESS_TOKEN", true))
                .andExpect(cookie().exists("ARIVOLI_REFRESH_TOKEN"));
    }

    @Test
    void sessionWithoutAuthorizationReturnsUnauthenticated() throws Exception {
        mockMvc.perform(get("/auth/session"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.authenticated").value(false));
    }
}
