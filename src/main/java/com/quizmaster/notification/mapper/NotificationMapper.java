package com.quizmaster.notification.mapper;

import com.quizmaster.notification.dto.NotificationResponse;
import com.quizmaster.notification.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .uuid(n.getUuid())
                .type(n.getType() != null ? n.getType().name() : null)
                .title(n.getTitle())
                .message(n.getMessage())
                .actionUrl(n.getActionUrl())
                .isRead(n.getIsRead())
                .readAt(n.getReadAt())
                .createdAt(n.getCreatedAt())
                .referenceUuid(n.getReferenceUuid())
                .referenceType(n.getReferenceType())
                .build();
    }
}
