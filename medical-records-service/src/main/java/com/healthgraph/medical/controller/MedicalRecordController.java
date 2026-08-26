package com.healthgraph.medical.controller;

import com.healthgraph.medical.dto.CreateMedicalRecordRequest;
import com.healthgraph.medical.dto.MedicalRecordResponse;
import com.healthgraph.medical.service.MedicalRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/records")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    @PostMapping
    public ResponseEntity<MedicalRecordResponse> createRecord(
            @Valid @RequestBody CreateMedicalRecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(medicalRecordService.createRecord(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalRecordResponse> getRecord(@PathVariable Long id) {
        return ResponseEntity.ok(medicalRecordService.getRecordById(id));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<MedicalRecordResponse>> getRecordsByPatient(@PathVariable String patientId) {
        return ResponseEntity.ok(medicalRecordService.getRecordsByPatientId(patientId));
    }

    @GetMapping("/patient/{patientId}/type/{recordType}")
    public ResponseEntity<List<MedicalRecordResponse>> getRecordsByType(
            @PathVariable String patientId, @PathVariable String recordType) {
        return ResponseEntity.ok(medicalRecordService.getRecordsByType(patientId, recordType));
    }

    @GetMapping("/patient/{patientId}/date-range")
    public ResponseEntity<List<MedicalRecordResponse>> getRecordsByDateRange(
            @PathVariable String patientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(medicalRecordService.getRecordsByDateRange(patientId, startDate, endDate));
    }

    @GetMapping("/patient/{patientId}/search")
    public ResponseEntity<List<MedicalRecordResponse>> searchRecords(
            @PathVariable String patientId, @RequestParam String keyword) {
        return ResponseEntity.ok(medicalRecordService.searchRecords(patientId, keyword));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalRecordResponse> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody CreateMedicalRecordRequest request) {
        return ResponseEntity.ok(medicalRecordService.updateRecord(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        medicalRecordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}
