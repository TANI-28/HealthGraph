package com.healthgraph.patient.service;

import com.healthgraph.patient.dto.CreatePatientRequest;
import com.healthgraph.patient.dto.PatientResponse;
import com.healthgraph.patient.model.Patient;
import com.healthgraph.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "patient:";

    public PatientResponse createPatient(CreatePatientRequest request, String userId) {
        if (patientRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Patient patient = Patient.builder()
                .userId(userId)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .dateOfBirth(request.getDateOfBirth())
                .gender(Patient.Gender.valueOf(request.getGender() != null ? request.getGender() : "OTHER"))
                .bloodGroup(request.getBloodGroup())
                .address(request.getAddress())
                .emergencyContact(request.getEmergencyContact())
                .emergencyContactPhone(request.getEmergencyContactPhone())
                .insuranceProvider(request.getInsuranceProvider())
                .insurancePolicyNumber(request.getInsurancePolicyNumber())
                .medicalRecordNumber("MRN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .build();

        Patient savedPatient = patientRepository.save(patient);
        cachePatient(savedPatient);
        return mapToResponse(savedPatient);
    }

    public PatientResponse getPatientById(Long id) {
        String cacheKey = CACHE_PREFIX + id;
        PatientResponse cached = (PatientResponse) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        PatientResponse response = mapToResponse(patient);
        redisTemplate.opsForValue().set(cacheKey, response, 1, TimeUnit.HOURS);
        return response;
    }

    public PatientResponse getPatientByUserId(String userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Patient not found for user: " + userId));
        return mapToResponse(patient);
    }

    public PatientResponse getPatientByEmail(String email) {
        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Patient not found with email: " + email));
        return mapToResponse(patient);
    }

    public List<PatientResponse> searchPatients(String lastName) {
        return patientRepository.findByLastNameContainingIgnoreCase(lastName)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public PatientResponse updatePatient(Long id, CreatePatientRequest request) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setAddress(request.getAddress());
        patient.setEmergencyContact(request.getEmergencyContact());
        patient.setEmergencyContactPhone(request.getEmergencyContactPhone());
        patient.setInsuranceProvider(request.getInsuranceProvider());
        patient.setInsurancePolicyNumber(request.getInsurancePolicyNumber());

        Patient updatedPatient = patientRepository.save(patient);
        evictCache(id);
        cachePatient(updatedPatient);
        return mapToResponse(updatedPatient);
    }

    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
        evictCache(id);
    }

    private void cachePatient(Patient patient) {
        String cacheKey = CACHE_PREFIX + patient.getId();
        redisTemplate.opsForValue().set(cacheKey, mapToResponse(patient), 1, TimeUnit.HOURS);
    }

    private void evictCache(Long id) {
        redisTemplate.delete(CACHE_PREFIX + id);
    }

    private PatientResponse mapToResponse(Patient patient) {
        PatientResponse response = new PatientResponse();
        response.setId(patient.getId());
        response.setUserId(patient.getUserId());
        response.setFirstName(patient.getFirstName());
        response.setLastName(patient.getLastName());
        response.setEmail(patient.getEmail());
        response.setPhoneNumber(patient.getPhoneNumber());
        response.setDateOfBirth(patient.getDateOfBirth());
        response.setGender(patient.getGender() != null ? patient.getGender().name() : null);
        response.setBloodGroup(patient.getBloodGroup());
        response.setAddress(patient.getAddress());
        response.setEmergencyContact(patient.getEmergencyContact());
        response.setEmergencyContactPhone(patient.getEmergencyContactPhone());
        response.setInsuranceProvider(patient.getInsuranceProvider());
        response.setInsurancePolicyNumber(patient.getInsurancePolicyNumber());
        response.setMedicalRecordNumber(patient.getMedicalRecordNumber());
        response.setCreatedAt(patient.getCreatedAt());
        response.setUpdatedAt(patient.getUpdatedAt());
        return response;
    }
}
