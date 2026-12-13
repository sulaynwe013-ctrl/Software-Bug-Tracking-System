package com.example.bug_tracking.dto.requestDto;

import java.util.Set;

import com.example.bug_tracking.enums.BugPriority;
import com.example.bug_tracking.enums.BugSeverity;
import com.example.bug_tracking.enums.BugStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class BugRequestDto {
    @NotBlank
    @Size(max = 200)
    private String title;

    private String description;

    private String stepsToReproduce;

    private String expectedResult;

    private String actualResult;

    private BugStatus status;

    private BugPriority priority;

    private BugSeverity severity;

    @NotNull
    private Long projectId;

    @NotNull
    private Long reporterId;

    private Long assigneeId;

    //To set many labels
    private Set<Long> labelIds;
}
