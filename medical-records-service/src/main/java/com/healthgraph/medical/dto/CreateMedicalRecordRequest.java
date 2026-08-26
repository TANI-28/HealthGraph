package com.healthgraph.medical.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateMedicalRecordRequest {

    @NotBlank(message = "Patient ID is required")
    private String patientId;

    @NotBlank(message = "Record type is required")
    private String recordType;

    @NotBlank(message = "Title is required")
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
}
