package com.example.bug_tracking.service;

import java.util.List;

import com.example.bug_tracking.dto.responseDto.NotificationResponseDto;
import com.example.bug_tracking.enums.NotificationType;

public interface NotificationService {

    List<NotificationResponseDto> getMyNotifications();

    long getUnreadCount();

    NotificationResponseDto markAsRead(Long notificationId);

    void markAllAsRead();

    void deleteNotification(Long notificationId);

    void createNotification(
            Long userId,
            String title,
            String message,
            NotificationType type,
            Long referenceId,
            String referenceType);
}