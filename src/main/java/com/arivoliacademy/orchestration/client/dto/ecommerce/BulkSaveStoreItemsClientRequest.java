package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.math.BigDecimal;
import java.util.List;

public record BulkSaveStoreItemsClientRequest(List<Row> items) {

    public record Row(
            String itemId,
            Boolean listed,
            BigDecimal mrp,
            BigDecimal sellingPrice,
            Long version
    ) {
    }
}
