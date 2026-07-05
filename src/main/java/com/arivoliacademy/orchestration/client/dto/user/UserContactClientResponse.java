package com.arivoliacademy.orchestration.client.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserContactClientResponse {

    private String id;
    private String userProfileId;
    private String email;
    private String mobileNumber;
    private String alternateMobileNumber;
    private String whatsappNumber;
    private String preferredContactMethod;
    private Instant createdDate;
    private Instant updatedDate;
}
