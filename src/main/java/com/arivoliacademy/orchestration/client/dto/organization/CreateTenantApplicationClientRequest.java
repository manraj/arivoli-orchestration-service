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
public class CreateTenantApplicationClientRequest {

    @NotBlank
    private String tenantId;

    @NotNull
    private String applicationCode;

    private String status;
}
