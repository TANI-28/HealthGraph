package com.healthgraph.patient.repository;

import com.healthgraph.patient.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByUserId(String userId);
    Optional<Patient> findByEmail(String email);
    Optional<Patient> findByMedicalRecordNumber(String medicalRecordNumber);
    boolean existsByEmail(String email);
    List<Patient> findByLastNameContainingIgnoreCase(String lastName);
}
