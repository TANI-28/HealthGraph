package com.healthgraph.timeline.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class DiagnosisDto {
    private String diagnosisId;
    private String name;
    private String description;
    private String icdCode;
    private LocalDateTime diagnosedDate;
    private List<String> relatedMedications;
}
