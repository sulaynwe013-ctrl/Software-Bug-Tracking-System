package com.example.bug_tracking.models;
import com.example.bug_tracking.common.BaseEntity;
import com.example.bug_tracking.enums.NotificationType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
public class Notification extends BaseEntity {

    // User who receives the notification
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Notification title
    @Column(nullable = false, length = 100)
    private String title;

    // Notification message
    @Column(nullable = false, length = 500)
    private String message;

    // Notification type
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationType type;

    // Related Bug ID or Project ID
    private Long referenceId;

    // Related entity type (BUG or PROJECT)
    @Column(length = 20)
    private String referenceType;

    // Read status
    @Column(nullable = false)
    private boolean isRead = false;
}