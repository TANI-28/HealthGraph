package com.healthgraph.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class HealthAnalysisRequest {

    @NotBlank(message = "Patient ID is required")
    private String patientId;

    private String query;
    private List<Map<String, String>> medicalRecords;
    private String analysisType;
}
