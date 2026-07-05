package com.arivoliacademy.orchestration.mapper;

import com.arivoliacademy.orchestration.client.dto.auth.AuthSetupSuperAdminClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSigninClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthSignupClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.AuthTokenRefreshClientRequest;
import com.arivoliacademy.orchestration.client.dto.auth.AuthenticatedUserClientResponse;
import com.arivoliacademy.orchestration.client.dto.auth.SetupRequiredClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.CreateUserProfileClientRequest;
import com.arivoliacademy.orchestration.client.dto.user.UpdateUserContactClientRequest;
import com.arivoliacademy.orchestration.client.dto.user.UpdateUserPreferenceClientRequest;
import com.arivoliacademy.orchestration.client.dto.user.UserAddressClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserContactClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserDetailsClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserPreferenceClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserProfileClientResponse;
import com.arivoliacademy.orchestration.dto.request.AppCreateProfileRequest;
import com.arivoliacademy.orchestration.dto.request.AppSetupSuperAdminRequest;
import com.arivoliacademy.orchestration.dto.request.AppSigninRequest;
import com.arivoliacademy.orchestration.dto.request.AppSignupRequest;
import com.arivoliacademy.orchestration.dto.request.AppTokenRefreshRequest;
import com.arivoliacademy.orchestration.dto.request.AppUpdateContactRequest;
import com.arivoliacademy.orchestration.dto.request.AppUpdatePreferenceRequest;
import com.arivoliacademy.orchestration.dto.response.AppAddressResponse;
import com.arivoliacademy.orchestration.dto.response.AppAuthResponse;
import com.arivoliacademy.orchestration.dto.response.AppContactResponse;
import com.arivoliacademy.orchestration.dto.response.AppDashboardResponse;
import com.arivoliacademy.orchestration.dto.response.AppMeResponse;
import com.arivoliacademy.orchestration.dto.response.AppOnboardingResponse;
import com.arivoliacademy.orchestration.dto.response.AppPreferenceResponse;
import com.arivoliacademy.orchestration.dto.response.AppSetupRequiredResponse;
import com.arivoliacademy.orchestration.dto.response.AppUserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Mapper(componentModel = "spring")
public interface OrchestrationMapper {

    AuthSignupClientRequest toAuthSignupRequest(AppSignupRequest request);

    AuthSigninClientRequest toAuthSigninRequest(AppSigninRequest request);

    AuthTokenRefreshClientRequest toAuthRefreshRequest(AppTokenRefreshRequest request);

    AuthSetupSuperAdminClientRequest toAuthSetupSuperAdminRequest(AppSetupSuperAdminRequest request);

    CreateUserProfileClientRequest toCreateProfileRequest(AppCreateProfileRequest request);

    UpdateUserContactClientRequest toUpdateContactRequest(AppUpdateContactRequest request);

    UpdateUserPreferenceClientRequest toUpdatePreferenceRequest(AppUpdatePreferenceRequest request);

    AppSetupRequiredResponse toSetupRequiredResponse(SetupRequiredClientResponse response);

    AppUserResponse toAppUserResponse(AuthenticatedUserClientResponse response);

    @Mapping(target = "accessToken", source = "token.accessToken")
    @Mapping(target = "refreshToken", source = "token.refreshToken")
    @Mapping(target = "tokenType", source = "token.tokenType")
    @Mapping(target = "expiresIn", source = "token.expiresIn")
    @Mapping(target = "user", source = "token.user")
    @Mapping(target = "profile", source = "profile", qualifiedByName = "profileToAppUser")
    @Mapping(target = "profileAvailable", source = "profileAvailable")
    @Mapping(target = "onboardingRequired", source = "onboardingRequired")
    AppAuthResponse toAppAuthResponse(
            AuthTokenClientResponse token,
            UserProfileClientResponse profile,
            boolean profileAvailable,
            boolean onboardingRequired
    );

    default AppAuthResponse toAppAuthResponse(AuthTokenClientResponse token) {
        return toAppAuthResponse(token, null, false, true);
    }

    AppContactResponse toAppContactResponse(UserContactClientResponse contact);

    AppPreferenceResponse toAppPreferenceResponse(UserPreferenceClientResponse preference);

    AppAddressResponse toAppAddressResponse(UserAddressClientResponse address);

    List<AppAddressResponse> toAppAddressResponses(List<UserAddressClientResponse> addresses);

    @Mapping(target = "identity", source = "authUser")
    @Mapping(target = "profile", source = "details.profile", qualifiedByName = "profileToAppUser")
    @Mapping(target = "contact", source = "details.contact")
    @Mapping(target = "addresses", source = "details.addresses")
    @Mapping(target = "preference", source = "details.preference")
    @Mapping(target = "profileAvailable", source = "profileAvailable")
    @Mapping(target = "onboardingRequired", source = "onboardingRequired")
    @Mapping(target = "profileCompletionStatus", source = "profileCompletionStatus")
    AppMeResponse toAppMeResponse(
            AuthenticatedUserClientResponse authUser,
            UserDetailsClientResponse details,
            boolean profileAvailable,
            boolean onboardingRequired,
            String profileCompletionStatus
    );

    @Mapping(target = "profile", source = "details.profile", qualifiedByName = "profileToAppUser")
    @Mapping(target = "contact", source = "details.contact")
    @Mapping(target = "preference", source = "details.preference")
    @Mapping(target = "onboardingRequired", source = "onboardingRequired")
    @Mapping(target = "profileCompletionStatus", source = "profileCompletionStatus")
    AppOnboardingResponse toAppOnboardingResponse(
            UserDetailsClientResponse details,
            boolean onboardingRequired,
            String profileCompletionStatus
    );

    default AppDashboardResponse toAppDashboardResponse(
            AuthenticatedUserClientResponse authUser,
            UserDetailsClientResponse details,
            boolean onboardingRequired,
            String profileCompletionStatus
    ) {
        String displayName = resolveDisplayName(authUser, details);
        return AppDashboardResponse.builder()
                .displayName(displayName)
                .profileCompletionStatus(profileCompletionStatus)
                .onboardingRequired(onboardingRequired)
                .availableModules(placeholderModules())
                .build();
    }

    @Named("profileToAppUser")
    default AppUserResponse profileToAppUser(UserProfileClientResponse profile) {
        if (profile == null) {
            return null;
        }
        return AppUserResponse.builder()
                .userId(profile.getAuthUserId())
                .displayName(profile.getDisplayName())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .profileImageUrl(profile.getProfileImageUrl())
                .build();
    }

    default String resolveDisplayName(AuthenticatedUserClientResponse authUser, UserDetailsClientResponse details) {
        return Optional.ofNullable(details)
                .map(UserDetailsClientResponse::getProfile)
                .map(UserProfileClientResponse::getDisplayName)
                .orElse(authUser != null ? authUser.getDisplayName() : null);
    }

    default List<String> placeholderModules() {
        return Collections.emptyList();
    }
}
