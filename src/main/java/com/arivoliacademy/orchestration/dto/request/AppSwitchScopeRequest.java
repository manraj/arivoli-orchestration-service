package com.arivoliacademy.orchestration.dto.request;

import jakarta.validation.constraints.Size;

/** Blank ids mean "not at that level"; parent ids may be omitted and are filled from the hierarchy. */
public record AppSwitchScopeRequest(
        @Size(max = 36) String tenantId,
        @Size(max = 36) String organizationId,
        @Size(max = 36) String organizationUnitId
) {
}
