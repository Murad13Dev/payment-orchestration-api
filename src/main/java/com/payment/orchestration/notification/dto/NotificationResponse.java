package com.payment.orchestration.notification.dto;

import com.payment.orchestration.notification.entity.Notification;
import com.payment.orchestration.notification.enums.NotificationSeverity;
import com.payment.orchestration.notification.enums.NotificationType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class NotificationResponse {

    private UUID                 id;
    private NotificationType     type;
    private NotificationSeverity severity;
    private String               title;
    private String               body;
    private boolean              read;
    private UUID                 referenceId;
    private String               referenceType;
    private LocalDateTime        createdAt;

    public static NotificationResponse from(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .type(n.getType())
                .severity(n.getSeverity())
                .title(n.getTitle())
                .body(n.getBody())
                .read(n.isRead())
                .referenceId(n.getReferenceId())
                .referenceType(n.getReferenceType())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
