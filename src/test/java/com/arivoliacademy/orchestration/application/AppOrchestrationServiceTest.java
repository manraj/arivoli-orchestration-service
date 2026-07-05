package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.client.AuthServiceClient;
import com.arivoliacademy.orchestration.client.UserServiceClient;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthenticatedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.SetupRequiredClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.CreateUserProfileClientRequest;
import com.arivoliacademy.orchestration.client.dto.user.UserContactClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserDetailsClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserProfileClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppLogoutRequest;
import com.arivoliacademy.orchestration.dto.request.AppSetupSuperAdminRequest;
import com.arivoliacademy.orchestration.dto.request.AppSigninRequest;
import com.arivoliacademy.orchestration.dto.request.AppSignupRequest;
import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;
import com.arivoliacademy.orchestration.mapper.OrchestrationMapper;
import com.arivoliacademy.orchestration.support.OrchestrationTestJwtSupport;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppOrchestrationServiceTest {

    @Mock
    private AuthServiceClient authServiceClient;

    @Mock
    private UserServiceClient userServiceClient;

    @Mock
    private OrchestrationMapper orchestrationMapper;

    private AuthClientSupport authClientSupport;
    private UserProfileClientSupport userProfileClientSupport;

    @InjectMocks
    private AppOrchestrationService appOrchestrationService;

    private static final String AUTH_USER_ID = "11111111-1111-1111-1111-111111111111";
    private static final String ACCESS_TOKEN = OrchestrationTestJwtSupport.accessToken(AUTH_USER_ID);
    private static final String AUTHORIZATION = "Bearer " + ACCESS_TOKEN;

    @BeforeEach
    void setUp() {
        authClientSupport = new AuthClientSupport(authServiceClient);
        userProfileClientSupport = new UserProfileClientSupport(userServiceClient);
        appOrchestrationService = new AppOrchestrationService(
                authClientSupport,
                userProfileClientSupport,
                userServiceClient,
                orchestrationMapper
        );
    }

    @Test
    void signupOrchestrationSuccess() {
        AppSignupRequest request = new AppSignupRequest("demo", "demo@example.com", "password123", "Demo User");
        AuthTokenClientResponse token = authTokenResponse();
        UserProfileClientResponse profile = userProfile();

        when(authServiceClient.signup(any())).thenReturn(ApiResponse.success(token));
        when(userServiceClient.createProfile(any(), any(CreateUserProfileClientRequest.class)))
                .thenReturn(ApiResponse.success(profile));
        when(orchestrationMapper.toAppAuthResponse(token, profile, true, false))
                .thenReturn(com.arivoliacademy.orchestration.dto.response.AppAuthResponse.builder()
                        .accessToken(ACCESS_TOKEN)
                        .profileAvailable(true)
                        .onboardingRequired(false)
                        .build());

        var response = appOrchestrationService.signup(request);

        assertThat(response.isProfileAvailable()).isTrue();
        assertThat(response.isOnboardingRequired()).isFalse();
        verify(userServiceClient).createProfile(eq("Bearer " + ACCESS_TOKEN), any());
    }

    @Test
    void signinWithProfileSuccess() {
        AppSigninRequest request = new AppSigninRequest("demo@example.com", "password123");
        AuthTokenClientResponse token = authTokenResponse();
        UserDetailsClientResponse details = userDetails(userProfile());

        when(authServiceClient.signin(any())).thenReturn(ApiResponse.success(token));
        when(userServiceClient.getMe("Bearer " + ACCESS_TOKEN)).thenReturn(ApiResponse.success(details));
        when(orchestrationMapper.toAppAuthResponse(token, details.getProfile(), true, false))
                .thenReturn(com.arivoliacademy.orchestration.dto.response.AppAuthResponse.builder()
                        .profileAvailable(true)
                        .onboardingRequired(false)
                        .build());

        var response = appOrchestrationService.signin(request);

        assertThat(response.isProfileAvailable()).isTrue();
        assertThat(response.isOnboardingRequired()).isFalse();
    }

    @Test
    void signinWhenProfileMissing() {
        AppSigninRequest request = new AppSigninRequest("demo@example.com", "password123");
        AuthTokenClientResponse token = authTokenResponse();
        UserDetailsClientResponse details = userDetails(null);

        when(authServiceClient.signin(any())).thenReturn(ApiResponse.success(token));
        when(userServiceClient.getMe("Bearer " + ACCESS_TOKEN)).thenReturn(ApiResponse.success(details));
        when(orchestrationMapper.toAppAuthResponse(token, null, false, true))
                .thenReturn(com.arivoliacademy.orchestration.dto.response.AppAuthResponse.builder()
                        .profileAvailable(false)
                        .onboardingRequired(true)
                        .build());

        var response = appOrchestrationService.signin(request);

        assertThat(response.isProfileAvailable()).isFalse();
        assertThat(response.isOnboardingRequired()).isTrue();
    }

    @Test
    void signinWhenUserServiceUnavailable() {
        AppSigninRequest request = new AppSigninRequest("demo@example.com", "password123");
        AuthTokenClientResponse token = authTokenResponse();

        when(authServiceClient.signin(any())).thenReturn(ApiResponse.success(token));
        when(userServiceClient.getMe("Bearer " + ACCESS_TOKEN)).thenThrow(serviceUnavailableException());
        when(orchestrationMapper.toAppAuthResponse(token, null, false, true))
                .thenReturn(com.arivoliacademy.orchestration.dto.response.AppAuthResponse.builder()
                        .profileAvailable(false)
                        .onboardingRequired(true)
                        .build());

        var response = appOrchestrationService.signin(request);

        assertThat(response.isProfileAvailable()).isFalse();
        assertThat(response.isOnboardingRequired()).isTrue();
    }

    @Test
    void meResponseComposition() {
        AuthenticatedUserClientResponse authUser = authenticatedUser();
        UserDetailsClientResponse details = userDetails(userProfile());

        when(authServiceClient.me(AUTHORIZATION)).thenReturn(ApiResponse.success(authUser));
        when(userServiceClient.getMe(AUTHORIZATION)).thenReturn(ApiResponse.success(details));
        when(orchestrationMapper.toAppMeResponse(eq(authUser), eq(details), eq(true), eq(false), anyString()))
                .thenReturn(com.arivoliacademy.orchestration.dto.response.AppMeResponse.builder()
                        .profileAvailable(true)
                        .onboardingRequired(false)
                        .profileCompletionStatus("BASIC")
                        .build());

        var response = appOrchestrationService.me(AUTHORIZATION);

        assertThat(response.isProfileAvailable()).isTrue();
        assertThat(response.getProfileCompletionStatus()).isEqualTo("BASIC");
    }

    @Test
    void dashboardResponseComposition() {
        AuthenticatedUserClientResponse authUser = authenticatedUser();
        UserDetailsClientResponse details = userDetails(userProfile());

        when(authServiceClient.me(AUTHORIZATION)).thenReturn(ApiResponse.success(authUser));
        when(userServiceClient.getMe(AUTHORIZATION)).thenReturn(ApiResponse.success(details));
        when(orchestrationMapper.toAppDashboardResponse(eq(authUser), eq(details), eq(false), anyString()))
                .thenReturn(com.arivoliacademy.orchestration.dto.response.AppDashboardResponse.builder()
                        .displayName("Demo User")
                        .profileCompletionStatus("BASIC")
                        .onboardingRequired(false)
                        .availableModules(Collections.emptyList())
                        .build());

        var response = appOrchestrationService.dashboard(AUTHORIZATION);

        assertThat(response.getDisplayName()).isEqualTo("Demo User");
        assertThat(response.isOnboardingRequired()).isFalse();
    }

    @Test
    void setupRequiredForwarding() {
        SetupRequiredClientResponse setupRequired = SetupRequiredClientResponse.builder().setupRequired(true).build();
        when(authServiceClient.setupRequired()).thenReturn(ApiResponse.success(setupRequired));
        when(orchestrationMapper.toSetupRequiredResponse(setupRequired))
                .thenReturn(com.arivoliacademy.orchestration.dto.response.AppSetupRequiredResponse.builder()
                        .setupRequired(true)
                        .build());

        var response = appOrchestrationService.setupRequired();

        assertThat(response.isSetupRequired()).isTrue();
    }

    @Test
    void setupSuperAdminWorkflow() {
        AppSetupSuperAdminRequest request = new AppSetupSuperAdminRequest(
                "admin", "admin@example.com", "password123", "Super Admin"
        );
        AuthTokenClientResponse token = authTokenResponse();
        UserProfileClientResponse profile = userProfile();

        when(authServiceClient.setupSuperAdmin(any())).thenReturn(ApiResponse.success(token));
        when(userServiceClient.createProfile(any(), any())).thenReturn(ApiResponse.success(profile));
        when(orchestrationMapper.toAppAuthResponse(token, profile, true, false))
                .thenReturn(com.arivoliacademy.orchestration.dto.response.AppAuthResponse.builder()
                        .profileAvailable(true)
                        .onboardingRequired(false)
                        .build());

        var response = appOrchestrationService.setupSuperAdmin(request);

        assertThat(response.isProfileAvailable()).isTrue();
    }

    @Test
    void logoutWorkflow() {
        when(authServiceClient.logout(eq(AUTHORIZATION), any())).thenReturn(ApiResponse.success(null));

        appOrchestrationService.logout(AUTHORIZATION, new AppLogoutRequest("refresh-token"));

        verify(authServiceClient).logout(eq(AUTHORIZATION), any());
    }

    @Test
    void authServiceUnavailableThrowsServiceUnavailable() {
        when(authServiceClient.signin(any())).thenThrow(serviceUnavailableException());

        assertThatThrownBy(() -> appOrchestrationService.signin(
                new AppSigninRequest("demo@example.com", "password123")
        )).isInstanceOf(DownstreamServiceUnavailableException.class);
    }

    private AuthTokenClientResponse authTokenResponse() {
        return AuthTokenClientResponse.builder()
                .accessToken(ACCESS_TOKEN)
                .refreshToken("refresh-token")
                .tokenType("Bearer")
                .expiresIn(3600)
                .user(authenticatedUser())
                .build();
    }

    private AuthenticatedUserClientResponse authenticatedUser() {
        return AuthenticatedUserClientResponse.builder()
                .userId(AUTH_USER_ID)
                .username("demo")
                .email("demo@example.com")
                .displayName("Demo User")
                .roles(Set.of("USER"))
                .permissions(Set.of("USER_PROFILE_VIEW"))
                .build();
    }

    private UserProfileClientResponse userProfile() {
        return UserProfileClientResponse.builder()
                .id("profile-id")
                .authUserId(AUTH_USER_ID)
                .displayName("Demo User")
                .build();
    }

    private UserDetailsClientResponse userDetails(UserProfileClientResponse profile) {
        return UserDetailsClientResponse.builder()
                .profile(profile)
                .contact(UserContactClientResponse.builder().email("demo@example.com").build())
                .addresses(Collections.emptyList())
                .build();
    }

    private FeignException serviceUnavailableException() {
        Request request = Request.create(
                Request.HttpMethod.GET,
                "/api/user/v1/users/me",
                Collections.emptyMap(),
                null,
                StandardCharsets.UTF_8,
                new RequestTemplate()
        );
        return FeignException.errorStatus(
                "UserServiceClient#getMe",
                feign.Response.builder()
                        .status(503)
                        .request(request)
                        .build()
        );
    }
}
