package com.healthgraph.ocr.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class OcrResponse {
    private String extractedText;
    private String fileName;
    private int confidence;
    private ExtractedMedicalData medicalData;
}
