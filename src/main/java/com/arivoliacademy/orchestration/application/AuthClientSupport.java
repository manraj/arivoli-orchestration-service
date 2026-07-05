package com.arivoliacademy.orchestration.application;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.orchestration.client.AuthServiceClient;
import com.arivoliacademy.orchestration.exception.DownstreamServiceUnavailableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthClientSupport {

    private static final String SERVICE_NAME = "Authentication service";

    private final AuthServiceClient authServiceClient;

    public <T> T requireData(ApiResponse<T> response) {
        if (response == null || !response.success() || response.data() == null) {
            throw new DownstreamServiceUnavailableException(SERVICE_NAME);
        }
        return response.data();
    }

    public RuntimeException mapFeignException(FeignException ex) {
        if (ex.status() <= 0 || ex.status() == 503 || ex.status() == 502 || ex.status() == 504) {
            return new DownstreamServiceUnavailableException(SERVICE_NAME);
        }
        throw ex;
    }

    public AuthServiceClient client() {
        return authServiceClient;
    }
}
