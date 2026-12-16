package com.example.bug_tracking.service;

import com.example.bug_tracking.dto.responseDto.DashboardRecentResponseDto;
import com.example.bug_tracking.dto.responseDto.DashboardSummaryResponseDto;

public interface DashboardService {
    DashboardSummaryResponseDto getSummary();

    DashboardRecentResponseDto getRecent();
}
