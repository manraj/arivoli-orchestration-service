package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;
import java.time.Instant;

public record ItemClientResponse(
        String id,
        String tenantId,
        String productId,
        String sku,
        String barcode,
        String variantLabel,
        String unitOfMeasure,
        BigDecimal netQuantity,
        String imageUrl,
        String hsnCode,
        String status,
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
