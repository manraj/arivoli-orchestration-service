package com.arivoliacademy.orchestration.client.dto.ecommerce;

public record ProductImageClientRequest(
        String url,
        Integer sortOrder,
        Boolean primary
) {
}
