package com.arivoliacademy.orchestration.client.dto.ecommerce;

public record ProductImageClientResponse(
        String id,
        String url,
        int sortOrder,
        boolean primary
) {
}
