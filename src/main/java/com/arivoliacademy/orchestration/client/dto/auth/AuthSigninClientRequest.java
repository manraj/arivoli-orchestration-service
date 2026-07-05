package com.arivoliacademy.orchestration.client.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record AuthSigninClientRequest(
        @NotBlank String usernameOrEmail,
        @NotBlank String password
) {
}
