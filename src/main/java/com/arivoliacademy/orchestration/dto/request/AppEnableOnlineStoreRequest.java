package com.arivoliacademy.orchestration.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Admin UI request; the store is the organization, and its tenant and type are resolved from organization-service,
 * never trusted from the client.
 */
public record AppEnableOnlineStoreRequest(
        @NotBlank @Size(max = 36) String organizationId,
        @Size(max = 80) String slug,
        @Size(max = 150) String displayName,
        @Size(max = 20) String phone,
        @Email @Size(max = 150) String email,
        @DecimalMin("0.00") BigDecimal minOrderAmount,
        @DecimalMin("0.00") BigDecimal deliveryFee,
        Boolean codEnabled
) {
}
