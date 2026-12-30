package com.example.bug_tracking.service.serviceImpl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.responseDto.NotificationResponseDto;
import com.example.bug_tracking.enums.NotificationType;
import com.example.bug_tracking.models.Notification;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.NotificationRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    // Get authenticated user
    private User getAuthenticatedUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated");
        }

        String username = authentication.getName();

        return userRepository.findByUsernameAndEnabledTrue(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Authenticated user not found"));
    }

    // Create notification for a user
    @Override
    public void createNotification(
            Long userId,
            String title,
            String message,
            NotificationType type,
            Long referenceId,
            String referenceType) {

        User recipient = userRepository.findByIdAndEnabledTrue(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification recipient not found"));

        Notification notification = new Notification();

        notification.setUser(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setReferenceId(referenceId);
        notification.setReferenceType(referenceType);
        notification.setRead(false);

        notificationRepository.save(notification);
    }

    // Get current user's notifications
    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDto> getMyNotifications() {

        User currentUser = getAuthenticatedUser();

        return notificationRepository.findAllByUserId(currentUser.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get unread notification count
    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {

        User currentUser = getAuthenticatedUser();

        return notificationRepository.countUnreadByUserId(currentUser.getId());
    }

    // Mark one notification as read
    @Override
    public NotificationResponseDto markAsRead(Long notificationId) {

        User currentUser = getAuthenticatedUser();

        Notification notification = notificationRepository
                .findByIdAndUserId(notificationId, currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"));

        notification.setRead(true);

        return mapToResponse(notificationRepository.save(notification));
    }

    // Mark all notifications as read
    @Override
    public void markAllAsRead() {

        User currentUser = getAuthenticatedUser();

        List<Notification> notifications = notificationRepository.findAllUnreadByUserId(currentUser.getId());

        notifications.forEach(notification -> notification.setRead(true));

        notificationRepository.saveAll(notifications);
    }

    // Delete notification
    @Override
    public void deleteNotification(Long notificationId) {

        User currentUser = getAuthenticatedUser();

        Notification notification = notificationRepository
                .findByIdAndUserId(notificationId, currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"));

        notificationRepository.delete(notification);
    }

    // Convert Entity to DTO
    private NotificationResponseDto mapToResponse(Notification notification) {

        NotificationResponseDto response = new NotificationResponseDto();

        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setType(notification.getType());
        response.setReferenceId(notification.getReferenceId());
        response.setReferenceType(notification.getReferenceType());
        response.setRead(notification.isRead());
        response.setCreatedAt(notification.getCreatedAt());

        return response;
    }
}