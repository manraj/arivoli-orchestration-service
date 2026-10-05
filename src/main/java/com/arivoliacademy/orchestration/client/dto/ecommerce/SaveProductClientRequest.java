package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.util.List;

public record SaveProductClientRequest(
        String name,
        String slug,
        String brand,
        String shortDescription,
        String description,
        String categoryId,
        String tenantId,
        String primaryImageUrl,
        List<ProductImageClientRequest> galleryImages,
        Boolean activate
) {
}
