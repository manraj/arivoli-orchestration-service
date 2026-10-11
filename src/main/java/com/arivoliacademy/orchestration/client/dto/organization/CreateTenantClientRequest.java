package com.arivoliacademy.orchestration.client.dto.organization;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTenantClientRequest {

    @NotBlank
    @Size(max = 50)
    private String tenantCode;

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 200)
    private String displayName;

    private String status;

    @Size(max = 64)
    private String timezone;

    @Size(max = 20)
    private String defaultLocale;

    @Size(max = 40)
    private String businessDomainCode;
}
