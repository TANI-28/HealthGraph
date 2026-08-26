package com.healthgraph.notification.dto;

import lombok.Data;

@Data
public class NotificationRequest {
    private String userId;
    private String title;
    private String message;
    private String type;
    private String relatedEntityId;
    private String relatedEntityType;
}
