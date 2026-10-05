package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;

public record SaveItemClientRequest(
        String sku,
        String barcode,
        String variantLabel,
        String unitOfMeasure,
        BigDecimal netQuantity,
        String imageUrl,
        String hsnCode
) {
}
