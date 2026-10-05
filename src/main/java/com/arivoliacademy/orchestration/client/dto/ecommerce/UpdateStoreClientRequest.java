package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;

public record UpdateStoreClientRequest(
        String slug,
        String displayName,
        String phone,
        String email,
        BigDecimal minOrderAmount,
        BigDecimal deliveryFee,
        Boolean codEnabled,
        Long version
) {
}
