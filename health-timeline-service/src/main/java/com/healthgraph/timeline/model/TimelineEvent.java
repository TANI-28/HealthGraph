package com.healthgraph.timeline.model;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Node("TimelineEvent")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimelineEvent {

    @Id
    @GeneratedValue
    private Long id;

    private String eventId;
    private String patientId;
    private String eventType;
    private String title;
    private String description;
    private LocalDateTime eventDate;
    private String recordId;
    private String recordType;
    private Integer severity;
    private String tags;
}
