package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.time.Instant;

public record ProductListItemClientResponse(
        String id,
        String tenantId,
        String name,
        String slug,
        String brand,
        String categoryId,
        String categoryName,
        String status,
        String primaryImageUrl,
        long itemCount,
        String originStoreId,
        boolean canEdit,
        Instant updatedDate
) {
}
