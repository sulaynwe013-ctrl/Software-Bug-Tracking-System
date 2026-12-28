package com.example.bug_tracking.service;

import java.util.List;

import com.example.bug_tracking.dto.requestDto.ProjectMemberRequestDto;
import com.example.bug_tracking.dto.requestDto.ProjectMemberRoleRequestDto;
import com.example.bug_tracking.dto.responseDto.ProfileResponseDto;
import com.example.bug_tracking.dto.responseDto.ProjectMemberResponseDto;

public interface ProjectMemberService {

    ProjectMemberResponseDto addMember(ProjectMemberRequestDto request);

    List<ProjectMemberResponseDto> getMembersByProjectId(Long projectId);

    ProjectMemberResponseDto getMemberById(Long id);

    ProjectMemberResponseDto updateMemberRole(
            Long id, ProjectMemberRoleRequestDto request);

    void removeMember(Long id);

    List<ProjectMemberResponseDto> getProjectsByUser();

    // Get all users who have collaborated with current user
    List<ProfileResponseDto> getCollaborators();

    // Get another user's project contributions
    List<ProjectMemberResponseDto> getProjectsByUserId(Long userId);
}
