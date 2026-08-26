package com.healthgraph.timeline.dto;

import lombok.Data;

@Data
public class RecordRelationship {
    private String sourceRecordId;
    private String targetRecordId;
    private String relationshipType;
    private String description;
}
