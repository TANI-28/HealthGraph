package com.healthgraph.ocr.service;

import com.healthgraph.ocr.dto.ExtractedMedicalData;
import com.healthgraph.ocr.dto.OcrResponse;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class OcrService {

    @Value("${ocr.tesseract.datapath:/usr/local/share/tessdata}")
    private String tessDataPath;

    public OcrResponse extractText(String fileBase64, String fileName, String language) {
        try {
            byte[] imageBytes = Base64.getDecoder().decode(fileBase64);
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));

            ITesseract tesseract = new Tesseract();
            tesseract.setDatapath(tessDataPath);
            tesseract.setLanguage(language != null ? language : "eng");
            tesseract.setPageSegMode(3);

            String extractedText = tesseract.doOCR(image);
            ExtractedMedicalData medicalData = extractMedicalData(extractedText);

            return OcrResponse.builder()
                    .extractedText(extractedText)
                    .fileName(fileName)
                    .confidence(85)
                    .medicalData(medicalData)
                    .build();
        } catch (TesseractException | IOException e) {
            log.error("OCR processing failed", e);
            throw new RuntimeException("Failed to process image: " + e.getMessage());
        }
    }

    private ExtractedMedicalData extractMedicalData(String text) {
        ExtractedMedicalData data = new ExtractedMedicalData();

        data.setPatientName(extractField(text, "(?i)patient\\s*name\\s*[:\\s]+(.+)"));
        data.setDoctorName(extractField(text, "(?i)doctor\\s*name\\s*[:\\s]+(.+)"));
        data.setHospital(extractField(text, "(?i)hospital\\s*[:\\s]+(.+)"));
        data.setDate(extractField(text, "(?i)date\\s*[:\\s]+(.+)"));

        data.setDiagnoses(extractList(text, "(?i)diagnosis\\s*[:\\s]+(.+)"));
        data.setMedications(extractList(text, "(?i)medication\\s*[:\\s]+(.+)"));
        data.setLabResults(extractList(text, "(?i)lab\\s*results?\\s*[:\\s]+(.+)"));

        data.setReportType(detectReportType(text));

        return data;
    }

    private String extractField(String text, String regex) {
        Matcher matcher = Pattern.compile(regex).matcher(text);
        return matcher.find() ? matcher.group(1).trim() : null;
    }

    private List<String> extractList(String text, String regex) {
        List<String> items = new ArrayList<>();
        Matcher matcher = Pattern.compile(regex).matcher(text);
        while (matcher.find()) {
            String line = matcher.group(1).trim();
            String[] parts = line.split("[,;]");
            for (String part : parts) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    items.add(trimmed);
                }
            }
        }
        return items;
    }

    private String detectReportType(String text) {
        String lowerText = text.toLowerCase();
        if (lowerText.contains("blood") || lowerText.contains("hemoglobin") || lowerText.contains("cbc")) {
            return "LAB_REPORT";
        }
        if (lowerText.contains("x-ray") || lowerText.contains("mri") || lowerText.contains("ct scan")) {
            return "IMAGING";
        }
        if (lowerText.contains("prescription") || lowerText.contains("rx")) {
            return "PRESCRIPTION";
        }
        if (lowerText.contains("discharge")) {
            return "DISCHARGE_SUMMARY";
        }
        return "GENERAL";
    }
}
