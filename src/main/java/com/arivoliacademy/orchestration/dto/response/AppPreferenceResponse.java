package com.arivoliacademy.orchestration.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppPreferenceResponse {

    private String language;
    private String timezone;
    private boolean notificationEnabled;
    private boolean emailNotificationEnabled;
    private boolean smsNotificationEnabled;
    private boolean whatsappNotificationEnabled;
}
