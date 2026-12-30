package com.example.bug_tracking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.bug_tracking.models.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Get all notifications belonging to a user
    @Query("""
                SELECT n
                FROM Notification n
                WHERE n.user.id = :userId
                ORDER BY n.createdAt DESC
            """)
    List<Notification> findAllByUserId(@Param("userId") Long userId);

    // Count unread notifications
    @Query("""
                SELECT COUNT(n)
                FROM Notification n
                WHERE n.user.id = :userId
                AND n.isRead = false
            """)
    long countUnreadByUserId(@Param("userId") Long userId);

    // Find a notification belonging to a specific user
    @Query("""
                SELECT n
                FROM Notification n
                WHERE n.id = :notificationId
                AND n.user.id = :userId
            """)
    Optional<Notification> findByIdAndUserId(
            @Param("notificationId") Long notificationId,
            @Param("userId") Long userId);

    // Get all unread notifications belonging to a user
    @Query("""
                SELECT n
                FROM Notification n
                WHERE n.user.id = :userId
                AND n.isRead = false
            """)
    List<Notification> findAllUnreadByUserId(@Param("userId") Long userId);
}