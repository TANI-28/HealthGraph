package com.healthgraph.notification.service;

import com.healthgraph.notification.dto.NotificationEvent;
import com.healthgraph.notification.dto.NotificationRequest;
import com.healthgraph.notification.dto.NotificationResponse;
import com.healthgraph.notification.model.Notification;
import com.healthgraph.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    @KafkaListener(topics = "medical-record-created", groupId = "notification-group")
    public void handleMedicalRecordCreated(NotificationEvent event) {
        log.info("Notification: Medical record created for user: {}", event.getUserId());
        createNotification(event);
    }

    @KafkaListener(topics = "health-insights", groupId = "notification-group")
    public void handleHealthInsights(NotificationEvent event) {
        log.info("Notification: New health insight for user: {}", event.getUserId());
        createNotification(event);
        sendEmailNotification(event);
    }

    public NotificationResponse createNotification(NotificationRequest request) {
        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .title(request.getTitle())
                .message(request.getMessage())
                .type(Notification.NotificationType.valueOf(request.getType() != null ? request.getType() : "SYSTEM_NOTIFICATION"))
                .status(Notification.NotificationStatus.UNREAD)
                .relatedEntityId(request.getRelatedEntityId())
                .relatedEntityType(request.getRelatedEntityType())
                .build();

        Notification saved = notificationRepository.save(notification);
        log.info("Created notification {} for user {}", saved.getId(), request.getUserId());
        return mapToResponse(saved);
    }

    public void createNotification(NotificationEvent event) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(event.getUserId());
        request.setTitle(event.getTitle());
        request.setMessage(event.getMessage());
        request.setType(event.getType());
        request.setRelatedEntityId(event.getRelatedEntityId());
        request.setRelatedEntityType(event.getRelatedEntityType());
        createNotification(request);
    }

    public List<NotificationResponse> getUserNotifications(String userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<NotificationResponse> getUnreadNotifications(String userId) {
        return notificationRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                        userId, Notification.NotificationStatus.UNREAD)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public long getUnreadCount(String userId) {
        return notificationRepository.countByUserIdAndStatus(userId, Notification.NotificationStatus.UNREAD);
    }

    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId)
                .ifPresent(notification -> {
                    notification.setStatus(Notification.NotificationStatus.READ);
                    notification.setReadAt(java.time.LocalDateTime.now());
                    notificationRepository.save(notification);
                });
    }

    public void markAllAsRead(String userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                userId, Notification.NotificationStatus.UNREAD);
        unread.forEach(n -> {
            n.setStatus(Notification.NotificationStatus.READ);
            n.setReadAt(java.time.LocalDateTime.now());
        });
        notificationRepository.saveAll(unread);
    }

    private void sendEmailNotification(NotificationEvent event) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(event.getUserId());
            message.setSubject(event.getTitle());
            message.setText(event.getMessage());
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send email notification", e);
        }
    }

    private NotificationResponse mapToResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setUserId(notification.getUserId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setType(notification.getType().name());
        response.setStatus(notification.getStatus().name());
        response.setRelatedEntityId(notification.getRelatedEntityId());
        response.setRelatedEntityType(notification.getRelatedEntityType());
        response.setCreatedAt(notification.getCreatedAt());
        response.setReadAt(notification.getReadAt());
        return response;
    }
}
