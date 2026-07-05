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
public class AppContactResponse {

    private String email;
    private String mobileNumber;
    private String alternateMobileNumber;
    private String whatsappNumber;
    private String preferredContactMethod;
}
