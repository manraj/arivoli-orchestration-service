package com.arivoliacademy.orchestration.client.dto.ecommerce;

public record CategoryClientResponse(
        String id,
        String name,
        String slug,
        String parentId
) {
}
