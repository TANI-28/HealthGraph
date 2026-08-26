package com.healthgraph.timeline.dto;

import lombok.Data;

import java.util.List;

@Data
public class HealthTimelineResponse {
    private String patientId;
    private String patientName;
    private List<TimelineEventDto> events;
    private List<DiagnosisDto> diagnoses;
    private List<MedicationDto> medications;
    private List<RecordRelationship> relationships;
    private HealthSummary summary;
}
