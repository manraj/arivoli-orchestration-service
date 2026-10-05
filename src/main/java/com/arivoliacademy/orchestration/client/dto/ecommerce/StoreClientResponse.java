package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;
import java.time.Instant;

public record StoreClientResponse(
        String storeId,
        String tenantId,
        String organizationId,
        String slug,
        String displayName,
        String phone,
        String email,
        String status,
        BigDecimal minOrderAmount,
        BigDecimal deliveryFee,
        boolean codEnabled,
        String createdBy,
        Instant createdDate,
        String updatedBy,
        Instant updatedDate,
        Long version
) {
}
