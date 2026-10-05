package com.arivoliacademy.orchestration.client.dto.auth;

public record AuthSwitchScopeClientRequest(
        String tenantId,
        String organizationId,
        String organizationUnitId,
        String refreshToken
) {
}
