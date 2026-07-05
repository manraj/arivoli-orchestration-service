package com.arivoliacademy.orchestration.client.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record AuthTokenRefreshClientRequest(
        @NotBlank String refreshToken
) {
}
