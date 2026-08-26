package com.healthgraph.timeline.model;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Node("MedicalRecord")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordNode {

    @Id
    @GeneratedValue
    private Long id;

    private String recordId;
    private String patientId;
    private String recordType;
    private String title;
    private String description;
    private String diagnosis;
    private String doctorName;
    private String hospital;
    private LocalDateTime recordDate;
    private String status;

    @Relationship(type = "RELATED_TO", direction = Relationship.Direction.OUTGOING)
    @Builder.Default
    private List<MedicalRecordNode> relatedRecords = new ArrayList<>();

    @Relationship(type = "MENTIONS_MEDICATION", direction = Relationship.Direction.OUTGOING)
    @Builder.Default
    private List<MedicationNode> medications = new ArrayList<>();

    @Relationship(type = "MENTIONS_DIAGNOSIS", direction = Relationship.Direction.OUTGOING)
    @Builder.Default
    private List<DiagnosisNode> diagnoses = new ArrayList<>();
}
