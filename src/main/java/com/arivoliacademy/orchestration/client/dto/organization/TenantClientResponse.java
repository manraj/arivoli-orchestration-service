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
public class TenantClientResponse {

    private String id;
    private String tenantCode;
    private String name;
    private String displayName;
    private String status;
    private String timezone;
    private String defaultLocale;
    private String businessDomainCode;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
