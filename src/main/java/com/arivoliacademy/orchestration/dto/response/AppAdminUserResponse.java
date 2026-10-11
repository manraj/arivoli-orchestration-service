package com.arivoliacademy.orchestration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

/** A user in the admin user list, with the role assignments visible at the caller's access level. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppAdminUserResponse {

    private String id;
    private String username;
    private String email;
    private String displayName;
    private String status;
    private Instant lastLoginAt;
    private Instant createdAt;
    private List<Assignment> assignments;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Assignment {

        private Long assignmentId;
        private String roleCode;
        private AppAccessScopeResponse scope;
    }
}
