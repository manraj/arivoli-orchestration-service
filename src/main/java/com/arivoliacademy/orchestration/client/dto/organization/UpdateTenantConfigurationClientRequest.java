package com.arivoliacademy.orchestration.client.dto.organization;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTenantConfigurationClientRequest {

    @NotBlank
    @Size(max = 40)
    private String businessDomainCode;

    @Valid
    private List<AllowedType> types;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AllowedType {

        @NotBlank
        @Size(max = 40)
        private String typeCode;

        @Size(max = 100)
        private String label;

        @Size(max = 100)
        private String pluralLabel;
    }
}
