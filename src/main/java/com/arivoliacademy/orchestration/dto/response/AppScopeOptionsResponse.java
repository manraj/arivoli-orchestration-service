package com.arivoliacademy.orchestration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * The active level plus the levels where the user holds roles. Levels below an entry (for example a store inside an
 * assigned tenant) can also be entered; the client lists them from the organization endpoints.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppScopeOptionsResponse {

    private AppAccessScopeResponse active;

    @Builder.Default
    private List<Entry> entries = new ArrayList<>();

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Entry {

        private AppAccessScopeResponse scope;

        @Builder.Default
        private List<String> roles = new ArrayList<>();
    }
}
