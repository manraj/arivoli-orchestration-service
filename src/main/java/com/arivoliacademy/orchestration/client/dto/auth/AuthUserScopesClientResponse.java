package com.arivoliacademy.orchestration.client.dto.auth;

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
public class AuthUserScopesClientResponse {

    private ScopeClientResponse active;

    @Builder.Default
    private List<Assignment> assignments = new ArrayList<>();

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Assignment {

        private Long assignmentId;
        private String roleCode;
        private ScopeClientResponse scope;
    }
}
