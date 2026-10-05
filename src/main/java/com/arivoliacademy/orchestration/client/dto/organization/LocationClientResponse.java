package com.arivoliacademy.orchestration.client.dto.organization;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationClientResponse {

    private String id;
    private String tenantId;
    private String organizationId;
    private String locationCode;
    private String name;
    private String type;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String countryCode;
    private String timezone;
    private String status;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
