package com.arivoliacademy.orchestration.client.dto.ecommerce;

/** Passed through to ecommerce-service, which owns category validation and governance. */
public record SaveCategoryClientRequest(
        String name,
        String slug,
        String parentId,
        String description,
        String imageUrl,
        Integer sortOrder,
        String status,
        String tenantId,
        Long version
) {
}
