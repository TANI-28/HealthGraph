package com.healthgraph.ai.dto;

import lombok.Data;

@Data
public class OpenAiChatRequest {
    private String model;
    private java.util.List<OpenAiMessage> messages;
    private double temperature;
    private int maxTokens;
}
