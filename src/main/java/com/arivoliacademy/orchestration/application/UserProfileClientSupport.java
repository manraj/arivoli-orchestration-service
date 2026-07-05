package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;
import com.arivoliacademy.orchestration.client.UserServiceClient;
import com.arivoliacademy.orchestration.client.dto.user.UserDetailsClientResponse;
import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserProfileClientSupport {

    private static final String SERVICE_NAME = "User profile service";

    private final UserServiceClient userServiceClient;

    public Optional<UserDetailsClientResponse> findUserDetails(String authorization) {
        try {
            ApiResponse<UserDetailsClientResponse> response = userServiceClient.getMe(authorization);
            if (response == null || !response.success() || response.data() == null) {
                return Optional.empty();
            }
            return Optional.of(response.data());
        } catch (ResourceNotFoundException ex) {
            return Optional.empty();
        } catch (FeignException.NotFound ex) {
            return Optional.empty();
        }
    }

    public UserDetailsClientResponse requireUserDetails(String authorization) {
        try {
            ApiResponse<UserDetailsClientResponse> response = userServiceClient.getMe(authorization);
            if (response == null || !response.success() || response.data() == null) {
                throw new DownstreamServiceUnavailableException(SERVICE_NAME);
            }
            return response.data();
        } catch (FeignException ex) {
            if (ex.status() == 404) {
                throw new ResourceNotFoundException("User profile was not found.");
            }
            throw mapFeignException(ex);
        }
    }

    public boolean isUnavailable(FeignException ex) {
        return ex.status() <= 0 || ex.status() == 503 || ex.status() == 502 || ex.status() == 504;
    }

    public RuntimeException mapFeignException(FeignException ex) {
        if (isUnavailable(ex)) {
            return new DownstreamServiceUnavailableException(SERVICE_NAME);
        }
        throw ex;
    }
}
