package com.arivoliacademy.orchestration.client.dto.organization;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrganizationClientRequest {

    @NotBlank
    private String tenantId;

    @NotBlank
    @Size(max = 50)
    private String organizationCode;

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 200)
    private String displayName;

    @NotNull
    private String type;

    private String status;

    private Map<String, Object> attributes;
}
