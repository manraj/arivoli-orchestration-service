package com.arivoliacademy.orchestration.client.dto.ecommerce;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/** {@code children} is only present on tree responses. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CategoryClientResponse(
        String id,
        String tenantId,
        String parentId,
        String parentName,
        String name,
        String slug,
        String path,
        int depth,
        String description,
        String imageUrl,
        int sortOrder,
        String status,
        int childCount,
        long productCount,
        String originOrganizationId,
        String originStoreId,
        boolean canEdit,
        String createdBy,
        Instant createdDate,
        String updatedBy,
        Instant updatedDate,
        Long version,
        List<CategoryClientResponse> children
) {
}
