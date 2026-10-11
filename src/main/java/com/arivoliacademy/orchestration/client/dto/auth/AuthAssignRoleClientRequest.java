package com.arivoliacademy.orchestration.client.dto.auth;

public record AuthAssignRoleClientRequest(
        String roleCode,
        String tenantId,
        String organizationId,
        String organizationUnitId
) {
}
