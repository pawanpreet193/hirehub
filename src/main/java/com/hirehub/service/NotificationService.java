package com.hirehub.service;

import com.hirehub.domain.entity.Notification;
import com.hirehub.domain.enums.NotificationType;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {
    Notification createNotification(UUID userId, String title, String message, NotificationType type, UUID referenceId, String referenceType);
    void markAsRead(UUID notificationId, UUID userId);
    void markAllAsRead(UUID userId);
    long getUnreadCount(UUID userId);
    Page<Notification> getNotifications(UUID userId, Pageable pageable);
}
