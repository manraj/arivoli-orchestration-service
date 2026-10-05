package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.time.Instant;
import java.util.List;

public record ProductClientResponse(
        String id,
        String tenantId,
        String name,
        String slug,
        String brand,
        String shortDescription,
        String description,
        CategorySummaryClientResponse category,
        String status,
        String primaryImageUrl,
        List<ProductImageClientResponse> galleryImages,
        String originOrganizationId,
        String originStoreId,
        boolean canEdit,
        String createdBy,
        Instant createdDate,
        String updatedBy,
        Instant updatedDate,
        Long version
) {
}
