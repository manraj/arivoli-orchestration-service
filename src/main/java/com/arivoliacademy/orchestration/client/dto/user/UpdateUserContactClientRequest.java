package com.arivoliacademy.orchestration.client.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserContactClientRequest(
        @Email @Size(max = 255) String email,
        @Size(max = 20) String mobileNumber,
        @Size(max = 20) String alternateMobileNumber,
        @Size(max = 20) String whatsappNumber,
        String preferredContactMethod
) {
}
