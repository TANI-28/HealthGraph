package com.healthgraph.ocr.dto;

import lombok.Data;

import java.util.List;

@Data
public class ExtractedMedicalData {
    private String patientName;
    private String doctorName;
    private String hospital;
    private String date;
    private List<String> diagnoses;
    private List<String> medications;
    private List<String> labResults;
    private String reportType;
}
