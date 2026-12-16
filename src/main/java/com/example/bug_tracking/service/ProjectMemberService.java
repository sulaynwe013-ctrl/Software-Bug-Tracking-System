package com.example.bug_tracking.service;

import java.util.List;

import com.example.bug_tracking.dto.requestDto.ProjectMemberRequestDto;
import com.example.bug_tracking.dto.requestDto.ProjectMemberRoleRequestDto;
import com.example.bug_tracking.dto.responseDto.ProjectMemberResponseDto;

public interface ProjectMemberService {

    ProjectMemberResponseDto addMember(ProjectMemberRequestDto request);

    List<ProjectMemberResponseDto> getMembersByProjectId(Long projectId);

    ProjectMemberResponseDto getMemberById(Long id);

    ProjectMemberResponseDto updateMemberRole(
            Long id, ProjectMemberRoleRequestDto request);

    void removeMember(Long id);

    List<ProjectMemberResponseDto> getProjectsByUser();
}
