package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;

public record EnableStoreClientRequest(
        String storeId,
        String tenantId,
        String organizationId,
        String slug,
        String displayName,
        String phone,
        String email,
        BigDecimal minOrderAmount,
        BigDecimal deliveryFee,
        Boolean codEnabled
) {
}
