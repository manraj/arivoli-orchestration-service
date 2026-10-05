package com.arivoliacademy.orchestration.client.dto.organization;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrganizationMemberClientRequest {

    @NotBlank
    private String tenantId;

    @NotBlank
    private String organizationId;

    private String organizationUnitId;

    @NotBlank
    private String userId;

    @NotNull
    private String memberType;

    private String status;
}
