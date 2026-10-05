package com.arivoliacademy.orchestration.client.dto.ecommerce;

/** Passed through to ecommerce-service, which validates sibling reorder requests. */
public record ReorderCategoryClientItem(String id, Integer sortOrder) {
}
