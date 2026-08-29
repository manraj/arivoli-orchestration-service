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
import com.arivoliacademy.orchestration.dto.response.AppMeResponse;
import com.arivoliacademy.orchestration.dto.response.AppOnboardingResponse;
import com.arivoliacademy.orchestration.dto.response.AppPreferenceResponse;
import com.arivoliacademy.orchestration.dto.response.AppSetupRequiredResponse;
import com.arivoliacademy.orchestration.dto.response.AppUserResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-26T18:51:42+0530",
    comments = "version: 1.6.3, compiler: Eclipse JDT (IDE) 3.46.100.v20260624-0231, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class OrchestrationMapperImpl implements OrchestrationMapper {

    @Override
    public AuthSignupClientRequest toAuthSignupRequest(AppSignupRequest request) {
        if ( request == null ) {
            return null;
        }

        String username = null;
        String email = null;
        String password = null;
        String displayName = null;

        username = request.username();
        email = request.email();
        password = request.password();
        displayName = request.displayName();

        AuthSignupClientRequest authSignupClientRequest = new AuthSignupClientRequest( username, email, password, displayName );

        return authSignupClientRequest;
    }

    @Override
    public AuthSigninClientRequest toAuthSigninRequest(AppSigninRequest request) {
        if ( request == null ) {
            return null;
        }

        String usernameOrEmail = null;
        String password = null;

        usernameOrEmail = request.usernameOrEmail();
        password = request.password();

        AuthSigninClientRequest authSigninClientRequest = new AuthSigninClientRequest( usernameOrEmail, password );

        return authSigninClientRequest;
    }

    @Override
    public AuthTokenRefreshClientRequest toAuthRefreshRequest(AppTokenRefreshRequest request) {
        if ( request == null ) {
            return null;
        }

        String refreshToken = null;

        refreshToken = request.refreshToken();

        AuthTokenRefreshClientRequest authTokenRefreshClientRequest = new AuthTokenRefreshClientRequest( refreshToken );

        return authTokenRefreshClientRequest;
    }

    @Override
    public AuthSetupSuperAdminClientRequest toAuthSetupSuperAdminRequest(AppSetupSuperAdminRequest request) {
        if ( request == null ) {
            return null;
        }

        String username = null;
        String email = null;
        String password = null;
        String displayName = null;

        username = request.username();
        email = request.email();
        password = request.password();
        displayName = request.displayName();

        AuthSetupSuperAdminClientRequest authSetupSuperAdminClientRequest = new AuthSetupSuperAdminClientRequest( username, email, password, displayName );

        return authSetupSuperAdminClientRequest;
    }

    @Override
    public CreateUserProfileClientRequest toCreateProfileRequest(AppCreateProfileRequest request) {
        if ( request == null ) {
            return null;
        }

        String displayName = null;
        String firstName = null;
        String lastName = null;
        String gender = null;
        LocalDate dateOfBirth = null;
        String profileImageUrl = null;

        displayName = request.displayName();
        firstName = request.firstName();
        lastName = request.lastName();
        gender = request.gender();
        dateOfBirth = request.dateOfBirth();
        profileImageUrl = request.profileImageUrl();

        CreateUserProfileClientRequest createUserProfileClientRequest = new CreateUserProfileClientRequest( displayName, firstName, lastName, gender, dateOfBirth, profileImageUrl );

        return createUserProfileClientRequest;
    }

    @Override
    public UpdateUserContactClientRequest toUpdateContactRequest(AppUpdateContactRequest request) {
        if ( request == null ) {
            return null;
        }

        String email = null;
        String mobileNumber = null;
        String alternateMobileNumber = null;
        String whatsappNumber = null;
        String preferredContactMethod = null;

        email = request.email();
        mobileNumber = request.mobileNumber();
        alternateMobileNumber = request.alternateMobileNumber();
        whatsappNumber = request.whatsappNumber();
        preferredContactMethod = request.preferredContactMethod();

        UpdateUserContactClientRequest updateUserContactClientRequest = new UpdateUserContactClientRequest( email, mobileNumber, alternateMobileNumber, whatsappNumber, preferredContactMethod );

        return updateUserContactClientRequest;
    }

    @Override
    public UpdateUserPreferenceClientRequest toUpdatePreferenceRequest(AppUpdatePreferenceRequest request) {
        if ( request == null ) {
            return null;
        }

        String language = null;
        String timezone = null;
        Boolean notificationEnabled = null;
        Boolean emailNotificationEnabled = null;
        Boolean smsNotificationEnabled = null;
        Boolean whatsappNotificationEnabled = null;

        language = request.language();
        timezone = request.timezone();
        notificationEnabled = request.notificationEnabled();
        emailNotificationEnabled = request.emailNotificationEnabled();
        smsNotificationEnabled = request.smsNotificationEnabled();
        whatsappNotificationEnabled = request.whatsappNotificationEnabled();

        UpdateUserPreferenceClientRequest updateUserPreferenceClientRequest = new UpdateUserPreferenceClientRequest( language, timezone, notificationEnabled, emailNotificationEnabled, smsNotificationEnabled, whatsappNotificationEnabled );

        return updateUserPreferenceClientRequest;
    }

    @Override
    public AppSetupRequiredResponse toSetupRequiredResponse(SetupRequiredClientResponse response) {
        if ( response == null ) {
            return null;
        }

        AppSetupRequiredResponse.AppSetupRequiredResponseBuilder appSetupRequiredResponse = AppSetupRequiredResponse.builder();

        appSetupRequiredResponse.setupRequired( response.isSetupRequired() );

        return appSetupRequiredResponse.build();
    }

    @Override
    public AppUserResponse toAppUserResponse(AuthenticatedUserClientResponse response) {
        if ( response == null ) {
            return null;
        }

        AppUserResponse.AppUserResponseBuilder appUserResponse = AppUserResponse.builder();

        appUserResponse.displayName( response.getDisplayName() );
        appUserResponse.email( response.getEmail() );
        Set<String> set = response.getPermissions();
        if ( set != null ) {
            appUserResponse.permissions( new LinkedHashSet<String>( set ) );
        }
        Set<String> set1 = response.getRoles();
        if ( set1 != null ) {
            appUserResponse.roles( new LinkedHashSet<String>( set1 ) );
        }
        appUserResponse.userId( response.getUserId() );
        appUserResponse.username( response.getUsername() );

        return appUserResponse.build();
    }

    @Override
    public AppAuthResponse toAppAuthResponse(AuthTokenClientResponse token, UserProfileClientResponse profile, boolean profileAvailable, boolean onboardingRequired) {
        if ( token == null && profile == null ) {
            return null;
        }

        AppAuthResponse.AppAuthResponseBuilder appAuthResponse = AppAuthResponse.builder();

        if ( token != null ) {
            appAuthResponse.accessToken( token.getAccessToken() );
            appAuthResponse.refreshToken( token.getRefreshToken() );
            appAuthResponse.tokenType( token.getTokenType() );
            appAuthResponse.expiresIn( token.getExpiresIn() );
            appAuthResponse.user( toAppUserResponse( token.getUser() ) );
        }
        appAuthResponse.profile( profileToAppUser( profile ) );
        appAuthResponse.profileAvailable( profileAvailable );
        appAuthResponse.onboardingRequired( onboardingRequired );

        return appAuthResponse.build();
    }

    @Override
    public AppContactResponse toAppContactResponse(UserContactClientResponse contact) {
        if ( contact == null ) {
            return null;
        }

        AppContactResponse.AppContactResponseBuilder appContactResponse = AppContactResponse.builder();

        appContactResponse.alternateMobileNumber( contact.getAlternateMobileNumber() );
        appContactResponse.email( contact.getEmail() );
        appContactResponse.mobileNumber( contact.getMobileNumber() );
        appContactResponse.preferredContactMethod( contact.getPreferredContactMethod() );
        appContactResponse.whatsappNumber( contact.getWhatsappNumber() );

        return appContactResponse.build();
    }

    @Override
    public AppPreferenceResponse toAppPreferenceResponse(UserPreferenceClientResponse preference) {
        if ( preference == null ) {
            return null;
        }

        AppPreferenceResponse.AppPreferenceResponseBuilder appPreferenceResponse = AppPreferenceResponse.builder();

        appPreferenceResponse.emailNotificationEnabled( preference.isEmailNotificationEnabled() );
        appPreferenceResponse.language( preference.getLanguage() );
        appPreferenceResponse.notificationEnabled( preference.isNotificationEnabled() );
        appPreferenceResponse.smsNotificationEnabled( preference.isSmsNotificationEnabled() );
        appPreferenceResponse.timezone( preference.getTimezone() );
        appPreferenceResponse.whatsappNotificationEnabled( preference.isWhatsappNotificationEnabled() );

        return appPreferenceResponse.build();
    }

    @Override
    public AppAddressResponse toAppAddressResponse(UserAddressClientResponse address) {
        if ( address == null ) {
            return null;
        }

        AppAddressResponse.AppAddressResponseBuilder appAddressResponse = AppAddressResponse.builder();

        appAddressResponse.addressLine1( address.getAddressLine1() );
        appAddressResponse.addressLine2( address.getAddressLine2() );
        appAddressResponse.addressType( address.getAddressType() );
        appAddressResponse.city( address.getCity() );
        appAddressResponse.country( address.getCountry() );
        appAddressResponse.postalCode( address.getPostalCode() );
        appAddressResponse.primaryAddress( address.isPrimaryAddress() );
        appAddressResponse.state( address.getState() );

        return appAddressResponse.build();
    }

    @Override
    public List<AppAddressResponse> toAppAddressResponses(List<UserAddressClientResponse> addresses) {
        if ( addresses == null ) {
            return null;
        }

        List<AppAddressResponse> list = new ArrayList<AppAddressResponse>( addresses.size() );
        for ( UserAddressClientResponse userAddressClientResponse : addresses ) {
            list.add( toAppAddressResponse( userAddressClientResponse ) );
        }

        return list;
    }

    @Override
    public AppMeResponse toAppMeResponse(AuthenticatedUserClientResponse authUser, UserDetailsClientResponse details, boolean profileAvailable, boolean onboardingRequired, String profileCompletionStatus) {
        if ( authUser == null && details == null && profileCompletionStatus == null ) {
            return null;
        }

        AppMeResponse.AppMeResponseBuilder appMeResponse = AppMeResponse.builder();

        if ( details != null ) {
            appMeResponse.profile( profileToAppUser( details.getProfile() ) );
            appMeResponse.contact( toAppContactResponse( details.getContact() ) );
            appMeResponse.addresses( toAppAddressResponses( details.getAddresses() ) );
            appMeResponse.preference( toAppPreferenceResponse( details.getPreference() ) );
        }
        appMeResponse.identity( toAppUserResponse( authUser ) );
        appMeResponse.profileAvailable( profileAvailable );
        appMeResponse.onboardingRequired( onboardingRequired );
        appMeResponse.profileCompletionStatus( profileCompletionStatus );

        return appMeResponse.build();
    }

    @Override
    public AppOnboardingResponse toAppOnboardingResponse(UserDetailsClientResponse details, boolean onboardingRequired, String profileCompletionStatus) {
        if ( details == null && profileCompletionStatus == null ) {
            return null;
        }

        AppOnboardingResponse.AppOnboardingResponseBuilder appOnboardingResponse = AppOnboardingResponse.builder();

        if ( details != null ) {
            appOnboardingResponse.profile( profileToAppUser( details.getProfile() ) );
            appOnboardingResponse.contact( toAppContactResponse( details.getContact() ) );
            appOnboardingResponse.preference( toAppPreferenceResponse( details.getPreference() ) );
        }
        appOnboardingResponse.onboardingRequired( onboardingRequired );
        appOnboardingResponse.profileCompletionStatus( profileCompletionStatus );

        return appOnboardingResponse.build();
    }
}
