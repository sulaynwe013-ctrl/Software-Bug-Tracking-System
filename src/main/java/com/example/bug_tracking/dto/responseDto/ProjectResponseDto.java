package com.example.bug_tracking.dto.responseDto;

import java.time.LocalDateTime;

import com.example.bug_tracking.enums.ProjectStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponseDto {

    private Long id;
    private String projectName;
    private String projectKey;
    private String description;
    private ProjectStatus status;

    private Long createdById;
    private String createdByName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
