package com.arivoliacademy.orchestration.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AppLogoutRequest(
        @NotBlank String refreshToken
) {
}
