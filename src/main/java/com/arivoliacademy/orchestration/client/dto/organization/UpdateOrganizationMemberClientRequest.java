package com.arivoliacademy.orchestration.client.dto.organization;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrganizationMemberClientRequest {

    private String organizationUnitId;

    @NotNull
    private String memberType;

    @NotNull
    private String status;
}
