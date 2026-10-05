package com.arivoliacademy.orchestration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthSessionResponse {

    private boolean authenticated;
    private AuthUserSummaryResponse user;
    private AppAccessScopeResponse scope;
    private boolean onboardingRequired;

    public static AuthSessionResponse unauthenticated() {
        return AuthSessionResponse.builder()
                .authenticated(false)
                .onboardingRequired(false)
                .build();
    }
}
