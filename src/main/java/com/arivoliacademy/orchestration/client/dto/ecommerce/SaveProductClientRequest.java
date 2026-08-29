package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;
import java.util.List;

public record SaveProductClientRequest(
        String name,
        String slug,
        String sku,
        String shortDescription,
        String description,
        String categoryId,
        BigDecimal regularPrice,
        BigDecimal salePrice,
        Boolean trackInventory,
        Integer stockQuantity,
        String primaryImageUrl,
        List<ProductImageClientRequest> galleryImages,
        Boolean activate
) {
}
