package com.arivoliacademy.orchestration.client.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** A user from the auth service's scoped directory, with only the assignments inside the caller's level. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthScopedUserClientResponse {

    private String id;
    private String username;
    private String email;
    private String displayName;
    private String status;
    private Instant lastLoginAt;
    private Instant createdAt;

    @Builder.Default
    private List<AuthUserScopesClientResponse.Assignment> assignments = new ArrayList<>();
}
