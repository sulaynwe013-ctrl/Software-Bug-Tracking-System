package com.example.bug_tracking.dto.responseDto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BugCommentResponseDto {

    private Long id;

    private String content;

    private Long userId;

    private String username;

    private String profileImage;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
