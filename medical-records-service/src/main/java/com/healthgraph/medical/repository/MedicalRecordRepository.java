package com.healthgraph.medical.repository;

import com.healthgraph.medical.model.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByPatientIdOrderByRecordDateDesc(String patientId);
    List<MedicalRecord> findByPatientIdAndRecordType(String patientId, MedicalRecord.RecordType recordType);
    List<MedicalRecord> findByPatientIdAndRecordDateBetween(
            String patientId, LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT mr FROM MedicalRecord mr WHERE mr.patientId = :patientId AND " +
           "LOWER(mr.diagnosis) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(mr.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<MedicalRecord> searchByKeyword(@Param("patientId") String patientId, @Param("keyword") String keyword);

    List<MedicalRecord> findByPatientIdAndStatus(String patientId, MedicalRecord.RecordStatus status);
}
