package com.arivoliacademy.orchestration.client.dto.organization;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationClientResponse {

    private String id;
    private String tenantId;
    private String organizationCode;
    private String name;
    private String displayName;
    private String type;
    private String status;
    private Map<String, Object> attributes;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
