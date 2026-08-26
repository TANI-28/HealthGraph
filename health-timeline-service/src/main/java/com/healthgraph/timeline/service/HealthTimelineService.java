package com.healthgraph.timeline.service;

import com.healthgraph.timeline.dto.*;
import com.healthgraph.timeline.model.*;
import com.healthgraph.timeline.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HealthTimelineService {

    private final PatientNodeRepository patientNodeRepository;
    private final MedicalRecordNodeRepository medicalRecordNodeRepository;
    private final TimelineEventRepository timelineEventRepository;

    @KafkaListener(topics = "medical-record-created", groupId = "health-timeline-group")
    public void handleRecordCreated(RecordCreatedEvent event) {
        log.info("Received medical record created event: {}", event.getRecordId());

        PatientNode patient = patientNodeRepository.findByPatientId(event.getPatientId())
                .orElseGet(() -> createPatientNode(event.getPatientId(), event.getPatientId()));

        MedicalRecordNode recordNode = MedicalRecordNode.builder()
                .recordId(event.getRecordId().toString())
                .patientId(event.getPatientId())
                .recordType(event.getRecordType())
                .title(event.getTitle())
                .description(event.getDescription())
                .diagnosis(event.getDiagnosis())
                .doctorName(event.getDoctorName())
                .hospital(event.getHospital())
                .recordDate(LocalDateTime.parse(event.getRecordDate()))
                .status(event.getStatus())
                .build();

        MedicalRecordNode savedRecord = medicalRecordNodeRepository.save(recordNode);

        patient.getRecords().add(savedRecord);
        patientNodeRepository.save(patient);

        createTimelineEvent(patient, savedRecord);
    }

    public HealthTimelineResponse getPatientTimeline(String patientId) {
        PatientNode patient = patientNodeRepository.findByPatientIdWithAll(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found in timeline: " + patientId));

        List<TimelineEventDto> events = patient.getTimelineEvents().stream()
                .map(this::mapToTimelineEventDto)
                .sorted((a, b) -> b.getEventDate().compareTo(a.getEventDate()))
                .collect(Collectors.toList());

        List<DiagnosisDto> diagnoses = patient.getDiagnoses().stream()
                .map(this::mapToDiagnosisDto)
                .collect(Collectors.toList());

        List<MedicationDto> medications = patient.getMedications().stream()
                .map(this::mapToMedicationDto)
                .collect(Collectors.toList());

        HealthSummary summary = buildHealthSummary(patient);

        HealthTimelineResponse response = new HealthTimelineResponse();
        response.setPatientId(patientId);
        response.setPatientName(patient.getName());
        response.setEvents(events);
        response.setDiagnoses(diagnoses);
        response.setMedications(medications);
        response.setSummary(summary);
        return response;
    }

    public List<TimelineEventDto> getTimelineByType(String patientId, String eventType) {
        return timelineEventRepository.findByPatientIdAndEventType(patientId, eventType)
                .stream()
                .map(this::mapToTimelineEventDto)
                .collect(Collectors.toList());
    }

    public List<TimelineEventDto> getHighSeverityEvents(String patientId, int minSeverity) {
        return timelineEventRepository.findByPatientIdAndMinSeverity(patientId, minSeverity)
                .stream()
                .map(this::mapToTimelineEventDto)
                .collect(Collectors.toList());
    }

    private PatientNode createPatientNode(String patientId, String name) {
        PatientNode patient = PatientNode.builder()
                .patientId(patientId)
                .name(name)
                .build();
        return patientNodeRepository.save(patient);
    }

    private void createTimelineEvent(PatientNode patient, MedicalRecordNode record) {
        TimelineEvent event = TimelineEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .patientId(patient.getPatientId())
                .eventType(record.getRecordType())
                .title(record.getTitle())
                .description(record.getDescription())
                .eventDate(record.getRecordDate())
                .recordId(record.getRecordId())
                .recordType(record.getRecordType())
                .severity(calculateSeverity(record))
                .build();

        TimelineEvent savedEvent = timelineEventRepository.save(event);
        patient.getTimelineEvents().add(savedEvent);
        patientNodeRepository.save(patient);
    }

    private int calculateSeverity(MedicalRecordNode record) {
        if ("SURGERY".equals(record.getRecordType())) return 5;
        if ("CONSULTATION".equals(record.getRecordType())) return 3;
        if ("LAB_REPORT".equals(record.getRecordType())) return 2;
        return 1;
    }

    private HealthSummary buildHealthSummary(PatientNode patient) {
        HealthSummary summary = new HealthSummary();
        summary.setTotalRecords(patient.getRecords().size());
        summary.setTotalDiagnoses(patient.getDiagnoses().size());
        summary.setActiveMedications((int) patient.getMedications().stream()
                .filter(MedicationNode::isActive).count());
        summary.setTotalAppointments(patient.getTimelineEvents().size());

        if (!patient.getTimelineEvents().isEmpty()) {
            summary.setLastVisitDate(patient.getTimelineEvents().get(0).getEventDate().toString());
        }

        summary.setHealthRiskLevel(calculateRiskLevel(patient));
        return summary;
    }

    private String calculateRiskLevel(PatientNode patient) {
        long highSeverityCount = patient.getTimelineEvents().stream()
                .filter(e -> e.getSeverity() != null && e.getSeverity() >= 4)
                .count();

        if (highSeverityCount >= 5) return "HIGH";
        if (highSeverityCount >= 2) return "MEDIUM";
        return "LOW";
    }

    private TimelineEventDto mapToTimelineEventDto(TimelineEvent event) {
        TimelineEventDto dto = new TimelineEventDto();
        dto.setEventId(event.getEventId());
        dto.setEventType(event.getEventType());
        dto.setTitle(event.getTitle());
        dto.setDescription(event.getDescription());
        dto.setEventDate(event.getEventDate());
        dto.setRecordType(event.getRecordType());
        dto.setSeverity(event.getSeverity());
        return dto;
    }

    private DiagnosisDto mapToDiagnosisDto(DiagnosisNode diagnosis) {
        DiagnosisDto dto = new DiagnosisDto();
        dto.setDiagnosisId(diagnosis.getDiagnosisId());
        dto.setName(diagnosis.getName());
        dto.setDescription(diagnosis.getDescription());
        dto.setIcdCode(diagnosis.getIcdCode());
        dto.setDiagnosedDate(diagnosis.getDiagnosedDate());
        return dto;
    }

    private MedicationDto mapToMedicationDto(MedicationNode medication) {
        MedicationDto dto = new MedicationDto();
        dto.setMedicationId(medication.getMedicationId());
        dto.setName(medication.getName());
        dto.setDosage(medication.getDosage());
        dto.setFrequency(medication.getFrequency());
        dto.setPurpose(medication.getPurpose());
        dto.setStartDate(medication.getStartDate());
        dto.setEndDate(medication.getEndDate());
        dto.setActive(medication.isActive());
        return dto;
    }
}
