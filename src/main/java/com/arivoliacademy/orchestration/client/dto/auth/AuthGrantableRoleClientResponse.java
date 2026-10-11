package com.arivoliacademy.orchestration.client.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A role the caller may grant, and the level (PLATFORM, TENANT, ORGANIZATION, ORGANIZATION_UNIT) it is held at. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthGrantableRoleClientResponse {

    private String roleCode;
    private String level;
}
