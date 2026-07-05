package com.arivoliacademy.orchestration.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record AppUpdateContactRequest(
        @Email @Size(max = 255) String email,
        @Size(max = 20) String mobileNumber,
        @Size(max = 20) String alternateMobileNumber,
        @Size(max = 20) String whatsappNumber,
        String preferredContactMethod
) {
}
