package com.example.bug_tracking.dto.requestDto;

import com.example.bug_tracking.enums.ProjectRole;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor 
public class ProjectMemberRequestDto {

     @NotNull(message = "Project ID is required")
    private Long projectId;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Project role is required")
    private ProjectRole projectRole;
}
