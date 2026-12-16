
package com.example.bug_tracking.dto.responseDto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DashboardRecentResponseDto {

    private List<ProjectMemberResponseDto> recentProjects;

    private List<BugResponseDto> recentBugs;
}
