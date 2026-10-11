package com.arivoliacademy.orchestration.client.dto.organization;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessDomainClientResponse {

    private String code;
    private String name;
    private String description;

    @Builder.Default
    private List<String> typeCodes = new ArrayList<>();
}
