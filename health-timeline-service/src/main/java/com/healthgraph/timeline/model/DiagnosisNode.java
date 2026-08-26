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

@Node("Diagnosis")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosisNode {

    @Id
    @GeneratedValue
    private Long id;

    private String diagnosisId;
    private String name;
    private String description;
    private String icdCode;
    private LocalDateTime diagnosedDate;

    @Relationship(type = "TREATED_BY", direction = Relationship.Direction.OUTGOING)
    @Builder.Default
    private List<MedicationNode> treatments = new ArrayList<>();
}
