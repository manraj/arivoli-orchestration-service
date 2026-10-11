package com.arivoliacademy.orchestration.client.dto.organization;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantConfigurationClientResponse {

    private String tenantId;
    private String businessDomainCode;

    @Builder.Default
    private List<TenantNodeTypeClientResponse> types = new ArrayList<>();
}
