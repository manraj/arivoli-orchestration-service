package com.arivoliacademy.orchestration.client.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record AuthLogoutClientRequest(
        @NotBlank String refreshToken
) {
}
