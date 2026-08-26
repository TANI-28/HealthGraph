package com.healthgraph.patient.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PatientResponse {
    private Long id;
    private String userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private String bloodGroup;
    private String address;
    private String emergencyContact;
    private String emergencyContactPhone;
    private String insuranceProvider;
    private String insurancePolicyNumber;
    private String medicalRecordNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
