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
public class NodeTypeClientResponse {

    private String code;
    private String level;
    private String name;
    private String pluralName;

    @Builder.Default
    private List<String> capabilities = new ArrayList<>();
}
