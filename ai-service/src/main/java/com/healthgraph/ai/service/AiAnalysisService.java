package com.healthgraph.ai.service;

import com.healthgraph.ai.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiAnalysisService {

    private final WebClient openAiWebClient;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "ai-analysis:";
    private static final String SYSTEM_PROMPT = """
            You are a healthcare AI assistant specialized in analyzing medical records and detecting health patterns.
            You provide professional, evidence-based health analysis while being careful to:
            1. Never provide definitive diagnoses
            2. Always recommend consulting healthcare professionals
            3. Focus on patterns and trends in the medical data
            4. Provide actionable health recommendations
            5. Identify potential risk factors based on the data
            
            Format your response as JSON with the following structure:
            {
                "summary": "Brief summary of the analysis",
                "patterns": [
                    {
                        "patternType": "Type of pattern",
                        "description": "Description of the pattern",
                        "severity": "LOW/MEDIUM/HIGH",
                        "confidence": "percentage",
                        "recommendation": "Recommendation"
                    }
                ],
                "recommendations": ["List of recommendations"],
                "riskFactors": ["List of risk factors"]
            }
            """;

    @Async
    public void analyzeHealthPatternsAsync(HealthAnalysisRequest request) {
        analyzeHealthPatterns(request);
    }

    public HealthAnalysisResponse analyzeHealthPatterns(HealthAnalysisRequest request) {
        String cacheKey = CACHE_PREFIX + request.getPatientId() + ":" + request.getAnalysisType();
        HealthAnalysisResponse cached = (HealthAnalysisResponse) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        String prompt = buildAnalysisPrompt(request);

        OpenAiChatRequest chatRequest = new OpenAiChatRequest();
        chatRequest.setModel("gpt-4");
        chatRequest.setMessages(List.of(
                new OpenAiMessage("system", SYSTEM_PROMPT),
                new OpenAiMessage("user", prompt)
        ));
        chatRequest.setTemperature(0.3);
        chatRequest.setMaxTokens(2000);

        OpenAiChatResponse chatResponse = openAiWebClient.post()
                .uri("/chat/completions")
                .bodyValue(chatRequest)
                .retrieve()
                .bodyToMono(OpenAiChatResponse.class)
                .block();

        String aiResponse = chatResponse.getChoices().get(0).getMessage().getContent();
        HealthAnalysisResponse analysisResponse = parseAiResponse(request, aiResponse);

        redisTemplate.opsForValue().set(cacheKey, analysisResponse, 24, TimeUnit.HOURS);
        return analysisResponse;
    }

    public ChatResponse healthChat(ChatRequest request) {
        String systemMessage = """
                You are a friendly and helpful healthcare AI assistant. You help patients understand their 
                medical records, answer health-related questions, and provide general health guidance.
                Always remind patients to consult their healthcare provider for specific medical advice.
                Keep responses concise and easy to understand.
                """;

        String userMessage = request.getMessage();
        if (request.getContext() != null) {
            userMessage = "Context: " + request.getContext() + "\n\nUser Question: " + request.getMessage();
        }

        OpenAiChatRequest chatRequest = new OpenAiChatRequest();
        chatRequest.setModel("gpt-4");
        chatRequest.setMessages(List.of(
                new OpenAiMessage("system", systemMessage),
                new OpenAiMessage("user", userMessage)
        ));
        chatRequest.setTemperature(0.7);
        chatRequest.setMaxTokens(1000);

        OpenAiChatResponse chatResponse = openAiWebClient.post()
                .uri("/chat/completions")
                .bodyValue(chatRequest)
                .retrieve()
                .bodyToMono(OpenAiChatResponse.class)
                .block();

        return ChatResponse.builder()
                .response(chatResponse.getChoices().get(0).getMessage().getContent())
                .context(request.getContext())
                .build();
    }

    private String buildAnalysisPrompt(HealthAnalysisRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Analyze the following medical records for patient: ").append(request.getPatientId());
        prompt.append("\n\nAnalysis Type: ").append(request.getAnalysisType() != null ? request.getAnalysisType() : "comprehensive");
        prompt.append("\n\nMedical Records:\n");

        if (request.getMedicalRecords() != null) {
            for (Map<String, String> record : request.getMedicalRecords()) {
                prompt.append("- Type: ").append(record.getOrDefault("type", "unknown"));
                prompt.append(", Date: ").append(record.getOrDefault("date", "unknown"));
                prompt.append(", Diagnosis: ").append(record.getOrDefault("diagnosis", "none"));
                prompt.append(", Treatment: ").append(record.getOrDefault("treatment", "none"));
                prompt.append("\n");
            }
        }

        if (request.getQuery() != null) {
            prompt.append("\nSpecific question: ").append(request.getQuery());
        }

        return prompt.toString();
    }

    private HealthAnalysisResponse parseAiResponse(HealthAnalysisRequest request, String aiResponse) {
        List<HealthPattern> patterns = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();
        List<String> riskFactors = new ArrayList<>();

        try {
            String cleanedResponse = aiResponse.replaceAll("```json\\n?", "").replaceAll("```\\n?", "").trim();

            if (cleanedResponse.contains("\"patterns\"")) {
                String patternsSection = extractJsonArray(cleanedResponse, "patterns");
                if (!patternsSection.isEmpty()) {
                    String[] patternStrings = patternsSection.split("\\},\\s*\\{");
                    for (String patternStr : patternStrings) {
                        HealthPattern pattern = HealthPattern.builder()
                                .patternType(extractJsonValue(patternStr, "patternType"))
                                .description(extractJsonValue(patternStr, "description"))
                                .severity(extractJsonValue(patternStr, "severity"))
                                .confidence(extractJsonValue(patternStr, "confidence"))
                                .recommendation(extractJsonValue(patternStr, "recommendation"))
                                .build();
                        patterns.add(pattern);
                    }
                }
            }

            if (cleanedResponse.contains("\"recommendations\"")) {
                recommendations = extractStringList(cleanedResponse, "recommendations");
            }

            if (cleanedResponse.contains("\"riskFactors\"")) {
                riskFactors = extractStringList(cleanedResponse, "riskFactors");
            }
        } catch (Exception e) {
            log.error("Error parsing AI response", e);
            recommendations.add("Please consult with your healthcare provider for detailed analysis");
        }

        return HealthAnalysisResponse.builder()
                .patientId(request.getPatientId())
                .analysisType(request.getAnalysisType())
                .summary(extractJsonValue(aiResponse, "summary"))
                .patterns(patterns)
                .recommendations(recommendations)
                .riskFactors(riskFactors)
                .rawAnalysis(aiResponse)
                .build();
    }

    private String extractJsonArray(String json, String key) {
        int start = json.indexOf("\"" + key + "\":");
        if (start == -1) return "";
        start = json.indexOf("[", start);
        int end = json.indexOf("]", start);
        return json.substring(start + 1, end);
    }

    private String extractJsonValue(String json, String key) {
        int start = json.indexOf("\"" + key + "\":");
        if (start == -1) return "";
        start = json.indexOf("\"", start + key.length() + 3) + 1;
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }

    private List<String> extractStringList(String json, String key) {
        List<String> list = new ArrayList<>();
        String arrayStr = extractJsonArray(json, key);
        if (!arrayStr.isEmpty()) {
            String[] items = arrayStr.split(",");
            for (String item : items) {
                list.add(item.trim().replace("\"", ""));
            }
        }
        return list;
    }
}
