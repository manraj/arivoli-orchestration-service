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
public class AppOnboardingResponse {

    private AppUserResponse profile;
    private AppContactResponse contact;
    private AppPreferenceResponse preference;
    private boolean onboardingRequired;
    private String profileCompletionStatus;
}
