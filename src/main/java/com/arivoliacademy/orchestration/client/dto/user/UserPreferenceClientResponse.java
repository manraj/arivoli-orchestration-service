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
public class UserPreferenceClientResponse {

    private String id;
    private String userProfileId;
    private String language;
    private String timezone;
    private boolean notificationEnabled;
    private boolean emailNotificationEnabled;
    private boolean smsNotificationEnabled;
    private boolean whatsappNotificationEnabled;
    private Instant createdDate;
    private Instant updatedDate;
}
