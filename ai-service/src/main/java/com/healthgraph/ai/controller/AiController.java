package com.healthgraph.ai.controller;

import com.healthgraph.ai.dto.*;
import com.healthgraph.ai.service.AiAnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiAnalysisService aiAnalysisService;

    @PostMapping("/analyze")
    public ResponseEntity<HealthAnalysisResponse> analyzeHealthPatterns(
            @Valid @RequestBody HealthAnalysisRequest request) {
        return ResponseEntity.ok(aiAnalysisService.analyzeHealthPatterns(request));
    }

    @PostMapping("/analyze/async")
    public ResponseEntity<String> analyzeHealthPatternsAsync(
            @Valid @RequestBody HealthAnalysisRequest request) {
        aiAnalysisService.analyzeHealthPatternsAsync(request);
        return ResponseEntity.accepted().body("Analysis started. Results will be available shortly.");
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> healthChat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(aiAnalysisService.healthChat(request));
    }
}
