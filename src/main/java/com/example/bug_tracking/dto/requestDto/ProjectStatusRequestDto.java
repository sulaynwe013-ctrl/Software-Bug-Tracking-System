package com.example.bug_tracking.dto.requestDto;

import com.example.bug_tracking.enums.ProjectStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProjectStatusRequestDto {

    @NotNull
    private ProjectStatus status;
}