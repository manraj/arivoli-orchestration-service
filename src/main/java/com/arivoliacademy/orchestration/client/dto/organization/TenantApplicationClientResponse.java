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
public class TenantApplicationClientResponse {

    private String id;
    private String tenantId;
    private String applicationCode;
    private String status;
    private Instant enabledAt;
    private Instant disabledAt;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
