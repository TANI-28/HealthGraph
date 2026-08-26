package com.healthgraph.medical.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MedicalRecordResponse {
    private Long id;
    private String patientId;
    private String recordType;
    private String title;
    private String description;
    private String doctorName;
    private String hospital;
    private String department;
    private LocalDateTime recordDate;
    private String diagnosis;
    private String treatment;
    private String notes;
    private String attachments;
    private String fileUrl;
    private String fileType;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
