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
public class OrganizationMemberClientResponse {

    private String id;
    private String tenantId;
    private String organizationId;
    private String organizationUnitId;
    private String userId;
    private String memberType;
    private String status;
    private Instant joinedAt;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
