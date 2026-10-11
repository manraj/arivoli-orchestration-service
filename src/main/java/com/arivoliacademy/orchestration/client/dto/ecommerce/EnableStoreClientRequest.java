package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;

/** {@code storeId} is the organization id (D-10). */
public record EnableStoreClientRequest(
        String storeId,
        String tenantId,
        String slug,
        String displayName,
        String phone,
        String email,
        BigDecimal minOrderAmount,
        BigDecimal deliveryFee,
        Boolean codEnabled
) {
}
