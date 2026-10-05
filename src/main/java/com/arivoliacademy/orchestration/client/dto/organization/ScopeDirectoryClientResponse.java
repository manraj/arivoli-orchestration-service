package com.arivoliacademy.orchestration.client.dto.organization;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScopeDirectoryClientResponse {

    @Builder.Default
    private List<ScopeDirectoryEntryClientResponse> tenants = new ArrayList<>();

    @Builder.Default
    private List<ScopeDirectoryEntryClientResponse> organizations = new ArrayList<>();

    @Builder.Default
    private List<ScopeDirectoryEntryClientResponse> organizationUnits = new ArrayList<>();
}
