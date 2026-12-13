package com.example.bug_tracking.dto.responseDto;

import java.time.LocalDateTime;
import java.util.List;

import com.example.bug_tracking.enums.BugPriority;
import com.example.bug_tracking.enums.BugSeverity;
import com.example.bug_tracking.enums.BugStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class BugResponseDto {

    private Long id;

    private Integer issueNumber;

    private String title;

    private String description;

    private String stepsToReproduce;

    private String expectedResult;

    private String actualResult;

    private BugStatus status;

    private BugPriority priority;

    private BugSeverity severity;

    private Long projectId;

    private String projectName;

    private String projectKey;

    private Long reporterId;

    private String reporterName;

    private String reporterUsername;

    private Long assigneeId;

    private String assigneeName;

    private String assigneeUsername;

    private boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private List<LabelDto> labels;
}
