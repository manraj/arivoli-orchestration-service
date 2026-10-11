package com.arivoliacademy.orchestration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthSessionResponse {

    private boolean authenticated;
    private AuthUserSummaryResponse user;
    private AppAccessScopeResponse scope;
    /** Applications enabled for the session's tenant; null at platform level or when they cannot be resolved. */
    private List<String> enabledApplications;
    private boolean onboardingRequired;

    public static AuthSessionResponse unauthenticated() {
        return AuthSessionResponse.builder()
                .authenticated(false)
                .onboardingRequired(false)
                .build();
    }
}
