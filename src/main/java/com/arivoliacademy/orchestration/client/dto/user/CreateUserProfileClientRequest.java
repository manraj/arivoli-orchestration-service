package com.arivoliacademy.orchestration.client.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateUserProfileClientRequest(
        @NotBlank @Size(max = 150) String displayName,
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        String gender,
        LocalDate dateOfBirth,
        @Size(max = 500) String profileImageUrl
) {
}
