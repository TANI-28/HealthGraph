package com.healthgraph.timeline.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TimelineEventDto {
    private String eventId;
    private String eventType;
    private String title;
    private String description;
    private LocalDateTime eventDate;
    private String recordType;
    private Integer severity;
    private List<String> tags;
    private String relatedRecordId;
}
