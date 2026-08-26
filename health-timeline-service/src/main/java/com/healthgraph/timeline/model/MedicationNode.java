package com.healthgraph.timeline.model;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Node("Medication")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicationNode {

    @Id
    @GeneratedValue
    private Long id;

    private String medicationId;
    private String name;
    private String dosage;
    private String frequency;
    private String purpose;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean active;
}
