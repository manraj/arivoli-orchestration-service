package com.arivoliacademy.orchestration.client.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileClientResponse {

    private String id;
    private String authUserId;
    private String displayName;
    private String firstName;
    private String lastName;
    private String gender;
    private LocalDate dateOfBirth;
    private String profileImageUrl;
    private String status;
    private Instant createdDate;
    private Instant updatedDate;
}
