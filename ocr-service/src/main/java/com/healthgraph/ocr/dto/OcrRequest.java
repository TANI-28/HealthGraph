package com.healthgraph.ocr.dto;

import lombok.Data;

@Data
public class OcrRequest {
    private String fileBase64;
    private String fileName;
    private String fileType;
    private String language;
}
