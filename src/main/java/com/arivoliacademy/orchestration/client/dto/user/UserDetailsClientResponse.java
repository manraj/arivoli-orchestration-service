package com.arivoliacademy.orchestration.client.dto.user;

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
public class UserDetailsClientResponse {

    private UserProfileClientResponse profile;
    private UserContactClientResponse contact;
    private List<UserAddressClientResponse> addresses;
    private UserPreferenceClientResponse preference;
}
