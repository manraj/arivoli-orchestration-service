package com.arivoliacademy.orchestration.client;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.client.dto.user.CreateUserProfileClientRequest;
import com.arivoliacademy.orchestration.client.dto.user.UpdateUserContactClientRequest;
import com.arivoliacademy.orchestration.client.dto.user.UpdateUserPreferenceClientRequest;
import com.arivoliacademy.orchestration.client.dto.user.UserContactClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserDetailsClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserPreferenceClientResponse;
import com.arivoliacademy.orchestration.client.dto.user.UserProfileClientResponse;
import com.arivoliacademy.orchestration.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(
        name = "userServiceClient",
        url = "${services.user.base-url}",
        configuration = FeignClientConfiguration.class
)
public interface UserServiceClient {

    @GetMapping("/api/user/v1/users/me")
    ApiResponse<UserDetailsClientResponse> getMe(@RequestHeader("Authorization") String authorization);

    @PostMapping("/api/user/v1/users/me/profile")
    ApiResponse<UserProfileClientResponse> createProfile(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateUserProfileClientRequest request
    );

    @PutMapping("/api/user/v1/users/me/profile")
    ApiResponse<UserProfileClientResponse> updateProfile(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateUserProfileClientRequest request
    );

    @GetMapping("/api/user/v1/users/me/contact")
    ApiResponse<UserContactClientResponse> getContact(@RequestHeader("Authorization") String authorization);

    @PutMapping("/api/user/v1/users/me/contact")
    ApiResponse<UserContactClientResponse> updateContact(
            @RequestHeader("Authorization") String authorization,
            @RequestBody UpdateUserContactClientRequest request
    );

    @GetMapping("/api/user/v1/users/me/addresses")
    ApiResponse<?> getAddresses(@RequestHeader("Authorization") String authorization);

    @GetMapping("/api/user/v1/users/me/preferences")
    ApiResponse<UserPreferenceClientResponse> getPreferences(@RequestHeader("Authorization") String authorization);

    @PutMapping("/api/user/v1/users/me/preferences")
    ApiResponse<UserPreferenceClientResponse> updatePreferences(
            @RequestHeader("Authorization") String authorization,
            @RequestBody UpdateUserPreferenceClientRequest request
    );
}
