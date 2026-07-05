package com.arivoliacademy.orchestration.client.dto.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateUserPreferenceClientRequest(
        @Size(max = 10) String language,
        @Size(max = 50) String timezone,
        @NotNull Boolean notificationEnabled,
        @NotNull Boolean emailNotificationEnabled,
        @NotNull Boolean smsNotificationEnabled,
        @NotNull Boolean whatsappNotificationEnabled
) {
}
