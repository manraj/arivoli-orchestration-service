package com.arivoliacademy.orchestration.client.dto.organization;

import java.util.List;

public record ScopeDirectoryLookupClientRequest(
        List<String> tenantIds,
        List<String> organizationIds,
        List<String> organizationUnitIds
) {
}
