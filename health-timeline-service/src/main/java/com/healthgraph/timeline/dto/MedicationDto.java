package com.healthgraph.timeline.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MedicationDto {
    private String medicationId;
    private String name;
    private String dosage;
    private String frequency;
    private String purpose;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean active;
}
