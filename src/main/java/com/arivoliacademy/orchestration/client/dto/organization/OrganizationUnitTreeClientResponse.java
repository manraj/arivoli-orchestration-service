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
public class OrganizationUnitTreeClientResponse {

    private String id;
    private String tenantId;
    private String organizationId;
    private String parentUnitId;
    private String unitCode;
    private String name;
    private String type;
    private String status;
    private String locationId;

    @Builder.Default
    private List<OrganizationUnitTreeClientResponse> children = new ArrayList<>();
}
