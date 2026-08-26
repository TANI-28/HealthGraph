package com.healthgraph.medical.service;

import com.healthgraph.medical.dto.CreateMedicalRecordRequest;
import com.healthgraph.medical.dto.MedicalRecordResponse;
import com.healthgraph.medical.model.MedicalRecord;
import com.healthgraph.medical.repository.MedicalRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "medical-record:";
    private static final String KAFKA_TOPIC_RECORD_CREATED = "medical-record-created";

    public MedicalRecordResponse createRecord(CreateMedicalRecordRequest request) {
        MedicalRecord record = MedicalRecord.builder()
                .patientId(request.getPatientId())
                .recordType(MedicalRecord.RecordType.valueOf(request.getRecordType()))
                .title(request.getTitle())
                .description(request.getDescription())
                .doctorName(request.getDoctorName())
                .hospital(request.getHospital())
                .department(request.getDepartment())
                .recordDate(request.getRecordDate() != null ? request.getRecordDate() : LocalDateTime.now())
                .diagnosis(request.getDiagnosis())
                .treatment(request.getTreatment())
                .notes(request.getNotes())
                .attachments(request.getAttachments())
                .fileUrl(request.getFileUrl())
                .fileType(request.getFileType())
                .status(MedicalRecord.RecordStatus.ACTIVE)
                .build();

        MedicalRecord savedRecord = medicalRecordRepository.save(record);

        kafkaTemplate.send(KAFKA_TOPIC_RECORD_CREATED, savedRecord.getId().toString(), mapToResponse(savedRecord));

        return mapToResponse(savedRecord);
    }

    public MedicalRecordResponse getRecordById(Long id) {
        String cacheKey = CACHE_PREFIX + id;
        MedicalRecordResponse cached = (MedicalRecordResponse) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medical record not found with id: " + id));

        MedicalRecordResponse response = mapToResponse(record);
        redisTemplate.opsForValue().set(cacheKey, response, 2, TimeUnit.HOURS);
        return response;
    }

    public List<MedicalRecordResponse> getRecordsByPatientId(String patientId) {
        return medicalRecordRepository.findByPatientIdOrderByRecordDateDesc(patientId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<MedicalRecordResponse> getRecordsByType(String patientId, String recordType) {
        return medicalRecordRepository.findByPatientIdAndRecordType(
                        patientId, MedicalRecord.RecordType.valueOf(recordType))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<MedicalRecordResponse> getRecordsByDateRange(
            String patientId, LocalDateTime startDate, LocalDateTime endDate) {
        return medicalRecordRepository.findByPatientIdAndRecordDateBetween(patientId, startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<MedicalRecordResponse> searchRecords(String patientId, String keyword) {
        return medicalRecordRepository.searchByKeyword(patientId, keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public MedicalRecordResponse updateRecord(Long id, CreateMedicalRecordRequest request) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medical record not found with id: " + id));

        record.setTitle(request.getTitle());
        record.setDescription(request.getDescription());
        record.setDoctorName(request.getDoctorName());
        record.setHospital(request.getHospital());
        record.setDepartment(request.getDepartment());
        record.setDiagnosis(request.getDiagnosis());
        record.setTreatment(request.getTreatment());
        record.setNotes(request.getNotes());

        MedicalRecord updatedRecord = medicalRecordRepository.save(record);
        evictCache(id);
        return mapToResponse(updatedRecord);
    }

    public void deleteRecord(Long id) {
        medicalRecordRepository.deleteById(id);
        evictCache(id);
    }

    private void evictCache(Long id) {
        redisTemplate.delete(CACHE_PREFIX + id);
    }

    private MedicalRecordResponse mapToResponse(MedicalRecord record) {
        MedicalRecordResponse response = new MedicalRecordResponse();
        response.setId(record.getId());
        response.setPatientId(record.getPatientId());
        response.setRecordType(record.getRecordType().name());
        response.setTitle(record.getTitle());
        response.setDescription(record.getDescription());
        response.setDoctorName(record.getDoctorName());
        response.setHospital(record.getHospital());
        response.setDepartment(record.getDepartment());
        response.setRecordDate(record.getRecordDate());
        response.setDiagnosis(record.getDiagnosis());
        response.setTreatment(record.getTreatment());
        response.setNotes(record.getNotes());
        response.setAttachments(record.getAttachments());
        response.setFileUrl(record.getFileUrl());
        response.setFileType(record.getFileType());
        response.setStatus(record.getStatus().name());
        response.setCreatedAt(record.getCreatedAt());
        response.setUpdatedAt(record.getUpdatedAt());
        return response;
    }
}
