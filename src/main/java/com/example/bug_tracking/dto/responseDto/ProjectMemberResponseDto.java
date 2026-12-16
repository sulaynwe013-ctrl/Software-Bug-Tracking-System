package com.example.bug_tracking.dto.responseDto;

import java.time.LocalDateTime;

import com.example.bug_tracking.enums.ProjectRole;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMemberResponseDto {
    private Long id;

    private Long projectId;
    private String projectName;
    private String projectKey;

    private Long userId;
    private String username;
    private String email;

    private ProjectRole projectRole;

    private String projectDescription;

    private boolean active;
    private LocalDateTime removedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
