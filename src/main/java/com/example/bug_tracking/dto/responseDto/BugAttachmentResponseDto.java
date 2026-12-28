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
public class BugAttachmentResponseDto {

    private Long id;

    private String fileName;

    private String contentType;

    private Long fileSizeBytes;

    private Long uploadedById;

    private String username;

    private String profileImage;

    private LocalDateTime uploadedAt;
}