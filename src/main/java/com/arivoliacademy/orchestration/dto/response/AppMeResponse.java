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
public class AppMeResponse {

    private AppUserResponse identity;
    private AppUserResponse profile;
    private AppContactResponse contact;
    private List<AppAddressResponse> addresses;
    private AppPreferenceResponse preference;
    private boolean profileAvailable;
    private boolean onboardingRequired;
    private String profileCompletionStatus;
}
