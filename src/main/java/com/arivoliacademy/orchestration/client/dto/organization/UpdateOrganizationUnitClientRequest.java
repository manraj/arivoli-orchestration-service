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
public class UpdateOrganizationUnitClientRequest {

    private String parentUnitId;

    @NotBlank
    @Size(max = 150)
    private String name;

    @NotNull
    private String type;

    private String locationId;

    private Map<String, Object> attributes;
}
