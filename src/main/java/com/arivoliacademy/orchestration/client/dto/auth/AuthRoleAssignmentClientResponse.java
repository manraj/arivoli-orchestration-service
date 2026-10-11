package com.arivoliacademy.orchestration.client.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthRoleAssignmentClientResponse {

    private Long id;
    private String userId;
    private String roleCode;
    private String tenantId;
    private String organizationId;
    private String organizationUnitId;
    private boolean active;
}
