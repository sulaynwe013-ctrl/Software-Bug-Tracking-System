package com.example.bug_tracking.service;

import java.util.List;

import com.example.bug_tracking.dto.requestDto.ProjectRequestDto;
import com.example.bug_tracking.dto.responseDto.ProjectResponseDto;

public interface ProjectService {

    ProjectResponseDto createProject(ProjectRequestDto request);

    List<ProjectResponseDto> getAllProjects();

    ProjectResponseDto getProjectById(Long id);

    ProjectResponseDto getProjectByKey(String projectKey);

    ProjectResponseDto updateProject(Long id, ProjectRequestDto request);

    void deactivateProject(Long id);
}
