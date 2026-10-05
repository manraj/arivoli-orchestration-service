package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;
import java.time.Instant;

public record StoreItemClientResponse(
        String storeId,
        String itemId,
        String productId,
        String productName,
        String brand,
        String categoryId,
        String categoryName,
        String sku,
        String barcode,
        String variantLabel,
        String unitOfMeasure,
        BigDecimal netQuantity,
        String imageUrl,
        String itemStatus,
        String productStatus,
        String storeItemId,
        boolean listed,
        BigDecimal mrp,
        BigDecimal sellingPrice,
        String updatedBy,
        Instant updatedDate,
        Long version
) {
}
