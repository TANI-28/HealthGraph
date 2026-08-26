package com.healthgraph.timeline.dto;

import lombok.Data;

import java.util.Map;

@Data
public class RecordCreatedEvent {
    private Long recordId;
    private String patientId;
    private String recordType;
    private String title;
    private String description;
    private String diagnosis;
    private String doctorName;
    private String hospital;
    private String recordDate;
    private String status;
}
