package com.arivoliacademy.orchestration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** An access level with display names; names are null when the organization service cannot resolve them. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppAccessScopeResponse {

    private String level;
    private String tenantId;
    private String tenantName;
    private String organizationId;
    private String organizationName;
    private String organizationUnitId;
    private String organizationUnitName;
}
