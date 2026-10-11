package com.arivoliacademy.orchestration.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Send the lowest id of the place; parent ids may be omitted and are filled from the hierarchy. */
public record AppAssignRoleRequest(
        @NotBlank @Size(max = 50) String roleCode,
        @Size(max = 36) String tenantId,
        @Size(max = 36) String organizationId,
        @Size(max = 36) String organizationUnitId
) {
}
