package com.example.bug_tracking.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class DashboardSummaryResponseDto {

    private long totalProjects;
    private long totalBugs;
    private long openBugs;
    private long resolvedBugs;
}
