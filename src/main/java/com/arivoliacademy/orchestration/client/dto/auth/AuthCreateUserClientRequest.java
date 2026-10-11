package com.arivoliacademy.orchestration.client.dto.auth;

public record AuthCreateUserClientRequest(
        String username,
        String email,
        String displayName,
        String temporaryPassword,
        String roleCode,
        String tenantId,
        String organizationId,
        String organizationUnitId
) {
}
