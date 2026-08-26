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

@Node("Patient")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientNode {

    @Id
    @GeneratedValue
    private Long id;

    private String patientId;
    private String name;
    private String email;

    @Relationship(type = "HAS_RECORD", direction = Relationship.Direction.OUTGOING)
    @Builder.Default
    private List<MedicalRecordNode> records = new ArrayList<>();

    @Relationship(type = "HAS_TIMELINE_EVENT", direction = Relationship.Direction.OUTGOING)
    @Builder.Default
    private List<TimelineEvent> timelineEvents = new ArrayList<>();

    @Relationship(type = "HAS_DIAGNOSIS", direction = Relationship.Direction.OUTGOING)
    @Builder.Default
    private List<DiagnosisNode> diagnoses = new ArrayList<>();

    @Relationship(type = "TAKES_MEDICATION", direction = Relationship.Direction.OUTGOING)
    @Builder.Default
    private List<MedicationNode> medications = new ArrayList<>();
}
