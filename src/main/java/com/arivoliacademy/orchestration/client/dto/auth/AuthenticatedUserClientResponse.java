package com.arivoliacademy.orchestration.client.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticatedUserClientResponse {

    private String userId;
    private String username;
    private String email;
    private String displayName;
    private Set<String> roles;
    private Set<String> permissions;
    private String tenantId;
    private String organizationId;
    private Set<String> organizationIds;
    private String organizationUnitId;
    private Set<String> organizationUnitIds;
    private String scopeLevel;
}
