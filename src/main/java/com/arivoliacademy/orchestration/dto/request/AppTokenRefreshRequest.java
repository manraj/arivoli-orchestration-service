package com.arivoliacademy.orchestration.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AppTokenRefreshRequest(
        @NotBlank String refreshToken
) {
}
