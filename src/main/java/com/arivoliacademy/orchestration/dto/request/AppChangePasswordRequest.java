package com.arivoliacademy.orchestration.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AppChangePasswordRequest(
        @NotBlank @Size(max = 255) String usernameOrEmail,
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 8, max = 100) String newPassword
) {
}
