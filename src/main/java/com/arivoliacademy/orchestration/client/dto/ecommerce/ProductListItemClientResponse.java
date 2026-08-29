package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductListItemClientResponse(
        String id,
        String name,
        String slug,
        String sku,
        String categoryName,
        BigDecimal regularPrice,
        BigDecimal salePrice,
        String status,
        String stockStatus,
        Integer stockQuantity,
        boolean trackInventory,
        String primaryImageUrl,
        Instant updatedDate
) {
}
