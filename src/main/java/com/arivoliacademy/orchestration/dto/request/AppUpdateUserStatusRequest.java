package com.arivoliacademy.orchestration.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AppUpdateUserStatusRequest(@NotBlank @Pattern(regexp = "ACTIVE|INACTIVE") String status) {
}
