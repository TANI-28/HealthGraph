package com.healthgraph.ocr.controller;

import com.healthgraph.ocr.dto.OcrRequest;
import com.healthgraph.ocr.dto.OcrResponse;
import com.healthgraph.ocr.service.OcrService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ocr")
@RequiredArgsConstructor
public class OcrController {

    private final OcrService ocrService;

    @PostMapping("/extract")
    public ResponseEntity<OcrResponse> extractText(@RequestBody OcrRequest request) {
        return ResponseEntity.ok(ocrService.extractText(
                request.getFileBase64(),
                request.getFileName(),
                request.getLanguage()
        ));
    }
}
