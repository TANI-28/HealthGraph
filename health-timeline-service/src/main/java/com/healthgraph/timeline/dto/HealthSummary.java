package com.healthgraph.timeline.dto;

import lombok.Data;

@Data
public class HealthSummary {
    private int totalRecords;
    private int totalDiagnoses;
    private int activeMedications;
    private int totalAppointments;
    private String lastVisitDate;
    private String healthRiskLevel;
    private String recommendations;
}
