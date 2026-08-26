package com.healthgraph.ai.dto;

import lombok.Data;

@Data
public class ChatRequest {
    private String message;
    private String patientId;
    private String context;
}
