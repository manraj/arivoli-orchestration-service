package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.orchestration.client.UserServiceClient;
import com.arivoliacademy.orchestration.client.dto.auth.AuthChangePasswordClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthLogoutClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthenticatedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.CreateUserProfileClientRequest;
import com.arivoliacademy.orchestration.client.dto.user.UserDetailsClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserProfileClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppChangePasswordRequest;
import com.arivoliacademy.orchestration.dto.request.AppCreateProfileRequest;
import com.arivoliacademy.orchestration.dto.request.AppLogoutRequest;
import com.arivoliacademy.orchestration.dto.request.AppSetupSuperAdminRequest;
import com.arivoliacademy.orchestration.dto.request.AppSigninRequest;
import com.arivoliacademy.orchestration.dto.request.AppSignupRequest;
import com.arivoliacademy.orchestration.dto.request.AppTokenRefreshRequest;
import com.arivoliacademy.orchestration.dto.request.AppUpdateContactRequest;
import com.arivoliacademy.orchestration.dto.request.AppUpdatePreferenceRequest;
import com.arivoliacademy.orchestration.dto.response.AppAuthResponse;
import com.arivoliacademy.orchestration.dto.response.AppDashboardResponse;
import com.arivoliacademy.orchestration.dto.response.AppMeResponse;
import com.arivoliacademy.orchestration.dto.response.AppOnboardingResponse;
import com.arivoliacademy.orchestration.dto.response.AppSetupRequiredResponse;
import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;
import com.arivoliacademy.orchestration.mapper.OrchestrationMapper;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AppOrchestrationService {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthClientSupport authClientSupport;
    private final UserProfileClientSupport userProfileClientSupport;
    private final UserServiceClient userServiceClient;
    private final OrchestrationMapper orchestrationMapper;

    public AppSetupRequiredResponse setupRequired() {
        try {
            return orchestrationMapper.toSetupRequiredResponse(
                    authClientSupport.requireData(authClientSupport.client().setupRequired())
            );
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
    }

    public AppAuthResponse signup(AppSignupRequest request) {
        AuthTokenClientResponse token = signUpWithAuth(request);
        UserProfileClientResponse profile = createProfileWithToken(
                token.getAccessToken(),
                new CreateUserProfileClientRequest(request.displayName(), null, null, null, null, null)
        );
        boolean profileAvailable = profile != null;
        return orchestrationMapper.toAppAuthResponse(
                token,
                profile,
                profileAvailable,
                !profileAvailable
        );
    }

    public AppAuthResponse signin(AppSigninRequest request) {
        AuthTokenClientResponse token = signInWithAuth(request);
        return composeAuthResponseWithProfile(token);
    }

    /** Replaces the password using the current one (a temporary password at first sign-in) and signs the user in. */
    public AppAuthResponse changePassword(AppChangePasswordRequest request) {
        AuthTokenClientResponse token;
        try {
            token = authClientSupport.requireData(authClientSupport.client().changePassword(
                    new AuthChangePasswordClientRequest(
                            request.usernameOrEmail(), request.currentPassword(), request.newPassword())
            ));
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
        return composeAuthResponseWithProfile(token);
    }

    public AppAuthResponse refresh(AppTokenRefreshRequest request) {
        try {
            AuthTokenClientResponse token = authClientSupport.requireData(
                    authClientSupport.client().refresh(orchestrationMapper.toAuthRefreshRequest(request))
            );
            return composeAuthResponseWithProfile(token);
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
    }

    public void logout(String authorization, AppLogoutRequest request) {
        try {
            authClientSupport.client().logout(
                    authorization,
                    new AuthLogoutClientRequest(request.refreshToken())
            );
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
    }

    public AppMeResponse me(String authorization) {
        AuthenticatedUserClientResponse authUser = fetchAuthUser(authorization);
        UserDetailsClientResponse details = userProfileClientSupport.requireUserDetails(authorization);
        return buildMeResponse(authUser, details);
    }

    public AppDashboardResponse dashboard(String authorization) {
        AuthenticatedUserClientResponse authUser = fetchAuthUser(authorization);
        UserDetailsClientResponse details = userProfileClientSupport.requireUserDetails(authorization);
        boolean onboardingRequired = isOnboardingRequired(details);
        String completionStatus = resolveProfileCompletionStatus(details);
        return orchestrationMapper.toAppDashboardResponse(
                authUser,
                details,
                onboardingRequired,
                completionStatus
        );
    }

    public AppAuthResponse setupSuperAdmin(AppSetupSuperAdminRequest request) {
        AuthTokenClientResponse token;
        try {
            token = authClientSupport.requireData(
                    authClientSupport.client().setupSuperAdmin(
                            orchestrationMapper.toAuthSetupSuperAdminRequest(request)
                    )
            );
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }

        UserProfileClientResponse profile = createProfileWithToken(
                token.getAccessToken(),
                new CreateUserProfileClientRequest(request.displayName(), null, null, null, null, null)
        );

        boolean profileAvailable = profile != null;
        return orchestrationMapper.toAppAuthResponse(
                token,
                profile,
                profileAvailable,
                !profileAvailable
        );
    }

    public AppOnboardingResponse createProfile(String authorization, AppCreateProfileRequest request) {
        try {
            UserProfileClientResponse profile = authClientSupport.requireData(
                    userServiceClient.createProfile(
                            authorization,
                            orchestrationMapper.toCreateProfileRequest(request)
                    )
            );
            UserDetailsClientResponse details = userProfileClientSupport.requireUserDetails(authorization);
            if (details.getProfile() == null) {
                details.setProfile(profile);
            }
            return buildOnboardingResponse(details);
        } catch (FeignException ex) {
            throw userProfileClientSupport.mapFeignException(ex);
        }
    }

    public AppOnboardingResponse updateContact(String authorization, AppUpdateContactRequest request) {
        try {
            authClientSupport.requireData(
                    userServiceClient.updateContact(
                            authorization,
                            orchestrationMapper.toUpdateContactRequest(request)
                    )
            );
            UserDetailsClientResponse details = userProfileClientSupport.requireUserDetails(authorization);
            return buildOnboardingResponse(details);
        } catch (FeignException ex) {
            throw userProfileClientSupport.mapFeignException(ex);
        }
    }

    public AppOnboardingResponse updatePreferences(String authorization, AppUpdatePreferenceRequest request) {
        try {
            authClientSupport.requireData(
                    userServiceClient.updatePreferences(
                            authorization,
                            orchestrationMapper.toUpdatePreferenceRequest(request)
                    )
            );
            UserDetailsClientResponse details = userProfileClientSupport.requireUserDetails(authorization);
            return buildOnboardingResponse(details);
        } catch (FeignException ex) {
            throw userProfileClientSupport.mapFeignException(ex);
        }
    }

    private AuthTokenClientResponse signUpWithAuth(AppSignupRequest request) {
        try {
            return authClientSupport.requireData(
                    authClientSupport.client().signup(orchestrationMapper.toAuthSignupRequest(request))
            );
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
    }

    private AuthTokenClientResponse signInWithAuth(AppSigninRequest request) {
        try {
            return authClientSupport.requireData(
                    authClientSupport.client().signin(orchestrationMapper.toAuthSigninRequest(request))
            );
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
    }

    private AppAuthResponse composeAuthResponseWithProfile(AuthTokenClientResponse token) {
        String authorization = bearerToken(token.getAccessToken());
        try {
            return userProfileClientSupport.findUserDetails(authorization)
                    .map(details -> {
                        boolean onboardingRequired = isOnboardingRequired(details);
                        UserProfileClientResponse profile = details.getProfile();
                        boolean profileAvailable = profile != null;
                        return orchestrationMapper.toAppAuthResponse(
                                token,
                                profile,
                                profileAvailable,
                                onboardingRequired
                        );
                    })
                    .orElseGet(() -> orchestrationMapper.toAppAuthResponse(
                            token,
                            null,
                            false,
                            true
                    ));
        } catch (FeignException ex) {
            if (userProfileClientSupport.isUnavailable(ex) || ex.status() == 403) {
                return orchestrationMapper.toAppAuthResponse(token, null, false, true);
            }
            throw userProfileClientSupport.mapFeignException(ex);
        } catch (DownstreamServiceUnavailableException ex) {
            return orchestrationMapper.toAppAuthResponse(token, null, false, true);
        }
    }

    private UserProfileClientResponse createProfileWithToken(String accessToken, CreateUserProfileClientRequest request) {
        try {
            return authClientSupport.requireData(
                    userServiceClient.createProfile(bearerToken(accessToken), request)
            );
        } catch (FeignException ex) {
            if (ex.status() == 409) {
                return null;
            }
            if (userProfileClientSupport.isUnavailable(ex)) {
                return null;
            }
            throw userProfileClientSupport.mapFeignException(ex);
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private AuthenticatedUserClientResponse fetchAuthUser(String authorization) {
        try {
            return authClientSupport.requireData(authClientSupport.client().me(authorization));
        } catch (FeignException ex) {
            throw authClientSupport.mapFeignException(ex);
        }
    }

    private AppMeResponse buildMeResponse(AuthenticatedUserClientResponse authUser, UserDetailsClientResponse details) {
        boolean onboardingRequired = isOnboardingRequired(details);
        boolean profileAvailable = details != null && details.getProfile() != null;
        String completionStatus = resolveProfileCompletionStatus(details);
        return orchestrationMapper.toAppMeResponse(
                authUser,
                details,
                profileAvailable,
                onboardingRequired,
                completionStatus
        );
    }

    private AppOnboardingResponse buildOnboardingResponse(UserDetailsClientResponse details) {
        boolean onboardingRequired = isOnboardingRequired(details);
        String completionStatus = resolveProfileCompletionStatus(details);
        return orchestrationMapper.toAppOnboardingResponse(details, onboardingRequired, completionStatus);
    }

    private boolean isOnboardingRequired(UserDetailsClientResponse details) {
        return details == null || details.getProfile() == null;
    }

    private String resolveProfileCompletionStatus(UserDetailsClientResponse details) {
        if (details == null || details.getProfile() == null) {
            return "NOT_STARTED";
        }
        boolean hasContact = details.getContact() != null
                && (StringUtils.hasText(details.getContact().getEmail())
                || StringUtils.hasText(details.getContact().getMobileNumber()));
        boolean hasPreference = details.getPreference() != null;
        if (hasContact && hasPreference) {
            return "COMPLETE";
        }
        if (hasContact || hasPreference) {
            return "IN_PROGRESS";
        }
        return "BASIC";
    }

    private String bearerToken(String accessToken) {
        if (accessToken == null) {
            return null;
        }
        if (accessToken.startsWith(BEARER_PREFIX)) {
            return accessToken;
        }
        return BEARER_PREFIX + accessToken;
    }
}
