package com.healthgraph.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class HealthPattern {
    private String patternType;
    private String description;
    private String severity;
    private String confidence;
    private String recommendation;
}
