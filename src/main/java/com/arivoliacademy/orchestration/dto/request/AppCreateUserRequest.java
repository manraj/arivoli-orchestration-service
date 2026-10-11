package com.arivoliacademy.orchestration.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A new account with its first role; send the lowest id of the place, parents are filled from the hierarchy. */
public record AppCreateUserRequest(
        @NotBlank @Size(max = 100) String username,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 150) String displayName,
        @NotBlank @Size(min = 8, max = 100) String temporaryPassword,
        @NotBlank @Size(max = 50) String roleCode,
        @Size(max = 36) String tenantId,
        @Size(max = 36) String organizationId,
        @Size(max = 36) String organizationUnitId
) {
}
