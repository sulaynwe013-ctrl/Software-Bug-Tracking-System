package com.example.bug_tracking.service;

import java.util.List;

import com.example.bug_tracking.dto.requestDto.BugRequestDto;
import com.example.bug_tracking.dto.requestDto.BugStatusRequestDto;
import com.example.bug_tracking.dto.responseDto.BugResponseDto;
import com.example.bug_tracking.enums.BugStatus;

public interface BugService {
    BugResponseDto createBug(BugRequestDto request);

    List<BugResponseDto> getAllBugs();

    BugResponseDto getBugById(Long id);

    List<BugResponseDto> getBugsByProjectId(Long projectId);

    List<BugResponseDto> getBugsByProjectAndStatus(
            Long projectId, BugStatus status);

    BugResponseDto updateBug(Long id, BugRequestDto request);

    BugResponseDto updateBugStatus(
            Long id, BugStatusRequestDto request);

    void deleteBug(Long id);
}
