package com.quizmaster.notification.service;

import com.quizmaster.notification.dto.NotificationResponse;
import com.quizmaster.notification.dto.UnreadCountResponse;
import com.quizmaster.notification.entity.Notification;
import com.quizmaster.notification.enums.NotificationType;
import com.quizmaster.notification.exception.ResourceNotFoundException;
import com.quizmaster.notification.mapper.NotificationMapper;
import com.quizmaster.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final EmailSender emailSender;

    // ─── Creation (called by Kafka listeners) ────────────

    @Transactional
    public Notification create(Long userId, String userEmail, NotificationType type,
            String title, String message, String actionUrl,
            String referenceUuid, String referenceType) {

        Notification notification = Notification.builder()
                .userId(userId)
                .userEmail(userEmail)
                .type(type)
                .title(title)
                .message(message)
                .actionUrl(actionUrl)
                .referenceUuid(referenceUuid)
                .referenceType(referenceType)
                .isRead(false)
                .build();

        notification = notificationRepository.save(notification);
        log.info("Notification saved for user {} [{}]: {}", userId, type, title);

        emailSender.send(userEmail, title, message);
        return notification;
    }

    // ─── Query / read side (called by REST controller) ───

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(notificationMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UnreadCountResponse getUnreadCount(Long userId) {
        return new UnreadCountResponse(notificationRepository.countByUserIdAndIsReadFalse(userId));
    }

    @Transactional
    public NotificationResponse markAsRead(String uuid, Long userId) {
        Notification notification = notificationRepository.findByUuidAndUserId(uuid, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notification.setReadAt(Instant.now());
            notificationRepository.save(notification);
        }
        return notificationMapper.toResponse(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        int updated = notificationRepository.markAllReadForUser(userId, Instant.now());
        log.debug("Marked {} notifications read for user {}", updated, userId);
    }
}
