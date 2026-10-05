package com.arivoliacademy.orchestration.client.dto.organization;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationUnitClientResponse {

    private String id;
    private String tenantId;
    private String organizationId;
    private String parentUnitId;
    private String unitCode;
    private String name;
    private String type;
    private String status;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
