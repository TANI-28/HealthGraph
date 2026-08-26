package com.healthgraph.medical.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "medical_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String patientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecordType recordType;

    @Column(nullable = false)
    private String title;

    private String description;

    private String doctorName;

    private String hospital;

    private String department;

    private LocalDateTime recordDate;

    @Column(columnDefinition = "TEXT")
    private String diagnosis;

    private String treatment;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(columnDefinition = "TEXT")
    private String attachments;

    private String fileUrl;

    private String fileType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecordStatus status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum RecordType {
        LAB_REPORT, PRESCRIPTION, IMAGING, CONSULTATION, SURGERY, VACCINATION, ALLERGY, VITAL_SIGNS, DISCHARGE_SUMMARY
    }

    public enum RecordStatus {
        ACTIVE, ARCHIVED, PENDING_REVIEW
    }
}
