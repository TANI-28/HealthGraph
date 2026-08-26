package com.healthgraph.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class HealthAnalysisResponse {
    private String patientId;
    private String analysisType;
    private String summary;
    private List<HealthPattern> patterns;
    private List<String> recommendations;
    private List<String> riskFactors;
    private String rawAnalysis;
}
