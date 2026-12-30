package com.example.bug_tracking.dto.responseDto;

import java.time.LocalDateTime;

import com.example.bug_tracking.enums.NotificationType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationResponseDto {

    private Long id;

    private String title;

    private String message;

    private NotificationType type;

    private Long referenceId;

    private String referenceType;

    private boolean isRead;

    private LocalDateTime createdAt;
}