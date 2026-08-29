package com.arivoliacademy.orchestration.client.dto.ecommerce;

import java.util.List;

public record ProductPageClientResponse(
        List<ProductListItemClientResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
