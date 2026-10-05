package com.arivoliacademy.orchestration.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.client.AuthServiceClient;
import com.arivoliacademy.orchestration.client.OrganizationServiceClient;
import com.arivoliacademy.orchestration.client.UserServiceClient;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSwitchScopeClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthenticatedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryClientResponse;
import com.arivoliacademy.orchestration.client.dto.organization.ScopeDirectoryEntryClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserDetailsClientResponse;
import com.arivoliacademy.orchestration.support.OrchestrationTestJwtSupport;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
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

    @MockBean
    private OrganizationServiceClient organizationServiceClient;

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
                .andExpect(cookie().exists("__session"))
                .andExpect(cookie().httpOnly("__session", true));
    }

    @Test
    void sessionWithoutAuthorizationReturnsUnauthenticated() throws Exception {
        mockMvc.perform(get("/auth/session"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.authenticated").value(false));
    }

    @Test
    void switchScopeReissuesSessionCookieAndReturnsNamedLevel() throws Exception {
        String oldAccessToken = OrchestrationTestJwtSupport.accessToken(OrchestrationTestJwtSupport.randomAuthUserId());
        String newAuthorization = "Bearer new-access-token";
        when(organizationServiceClient.lookupScopeDirectory(any(), any())).thenReturn(ApiResponse.success(
                ScopeDirectoryClientResponse.builder()
                        .tenants(List.of(directoryEntry("tenant-1", "Sri Raja Group", "tenant-1", null)))
                        .organizations(List.of(directoryEntry("org-1", "Sri Raja Retail", "tenant-1", "org-1")))
                        .organizationUnits(List.of(directoryEntry("unit-1", "Main Store", "tenant-1", "org-1")))
                        .build()));
        when(authServiceClient.switchScope(eq("Bearer " + oldAccessToken), any())).thenReturn(ApiResponse.success(
                AuthTokenClientResponse.builder()
                        .accessToken("new-access-token")
                        .refreshToken("new-refresh-token")
                        .tokenType("Bearer")
                        .expiresIn(900)
                        .build()));
        when(authServiceClient.me(newAuthorization)).thenReturn(ApiResponse.success(
                AuthenticatedUserClientResponse.builder()
                        .userId("user-id")
                        .tenantId("tenant-1")
                        .organizationId("org-1")
                        .organizationUnitId("unit-1")
                        .scopeLevel("ORGANIZATION_UNIT")
                        .build()));
        when(userServiceClient.getMe(newAuthorization))
                .thenReturn(ApiResponse.success(UserDetailsClientResponse.builder().build()));

        MvcResult result = mockMvc.perform(post("/auth/scope")
                        .cookie(new Cookie("__session", sessionCookie(oldAccessToken, "refresh-1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"organizationUnitId\":\"unit-1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.scopeLevel").value("ORGANIZATION_UNIT"))
                .andExpect(jsonPath("$.data.scope.level").value("ORGANIZATION_UNIT"))
                .andExpect(jsonPath("$.data.scope.tenantName").value("Sri Raja Group"))
                .andExpect(jsonPath("$.data.scope.organizationUnitName").value("Main Store"))
                .andReturn();

        verify(authServiceClient).switchScope("Bearer " + oldAccessToken,
                new AuthSwitchScopeClientRequest("tenant-1", "org-1", "unit-1", "refresh-1"));
        List<String> sessionCookies = sessionCookieHeaders(result);
        assertThat(sessionCookies).hasSize(1);
        assertThat(decodeSession(sessionCookies.get(0))).contains("new-access-token", "new-refresh-token");
    }

    @Test
    void switchScopeRequiresSignIn() throws Exception {
        mockMvc.perform(post("/auth/scope")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenantId\":\"tenant-1\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutClearsSessionCookieWithoutRestoringIt() throws Exception {
        String accessToken = OrchestrationTestJwtSupport.accessToken(OrchestrationTestJwtSupport.randomAuthUserId());

        MvcResult result = mockMvc.perform(post("/auth/logout")
                        .cookie(new Cookie("__session", sessionCookie(accessToken, "refresh-1"))))
                .andExpect(status().isOk())
                .andReturn();

        List<String> sessionCookies = sessionCookieHeaders(result);
        assertThat(sessionCookies).hasSize(1);
        assertThat(sessionCookies.get(0)).contains("Max-Age=0");
    }

    private static String sessionCookie(String accessToken, String refreshToken) {
        String json = "{\"accessToken\":\"%s\",\"refreshToken\":\"%s\"}".formatted(accessToken, refreshToken);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    private static List<String> sessionCookieHeaders(MvcResult result) {
        return result.getResponse().getHeaders("Set-Cookie").stream()
                .filter(header -> header.startsWith("__session="))
                .toList();
    }

    private static String decodeSession(String setCookieHeader) {
        String value = setCookieHeader.substring("__session=".length(), setCookieHeader.indexOf(';'));
        return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private static ScopeDirectoryEntryClientResponse directoryEntry(
            String id, String name, String tenantId, String organizationId
    ) {
        return ScopeDirectoryEntryClientResponse.builder()
                .id(id)
                .name(name)
                .tenantId(tenantId)
                .organizationId(organizationId)
                .status("ACTIVE")
                .build();
    }
}
