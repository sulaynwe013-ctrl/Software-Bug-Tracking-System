package com.example.bug_tracking.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bug_tracking.dto.responseDto.DashboardRecentResponseDto;
import com.example.bug_tracking.dto.responseDto.DashboardSummaryResponseDto;
import com.example.bug_tracking.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponseDto> getSummary() {

        return ResponseEntity.ok(
                dashboardService.getSummary());
    }

    // Recent Projects and Recent Bugs
    @GetMapping("/recent")
    public ResponseEntity<DashboardRecentResponseDto> getRecent() {
        return ResponseEntity.ok(
                dashboardService.getRecent());
    }
}
