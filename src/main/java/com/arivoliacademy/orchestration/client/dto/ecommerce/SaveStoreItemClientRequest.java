package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;

public record SaveStoreItemClientRequest(
        Boolean listed,
        BigDecimal mrp,
        BigDecimal sellingPrice,
        Long version
) {
}
