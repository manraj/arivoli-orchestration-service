package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ProductClientResponse(
        String id,
        String name,
        String slug,
        String sku,
        String shortDescription,
        String description,
        CategorySummaryClientResponse category,
        BigDecimal regularPrice,
        BigDecimal salePrice,
        String status,
        boolean trackInventory,
        int stockQuantity,
        String stockStatus,
        String primaryImageUrl,
        List<ProductImageClientResponse> galleryImages,
        String createdBy,
        Instant createdDate,
        String updatedBy,
        Instant updatedDate
) {
}
