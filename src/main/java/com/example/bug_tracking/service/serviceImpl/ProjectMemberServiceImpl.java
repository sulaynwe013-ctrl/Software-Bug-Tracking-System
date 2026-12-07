package com.example.bug_tracking.service.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.requestDto.ProjectMemberRequestDto;
import com.example.bug_tracking.dto.requestDto.ProjectMemberRoleRequestDto;
import com.example.bug_tracking.dto.responseDto.ProjectMemberResponseDto;
import com.example.bug_tracking.models.Project;
import com.example.bug_tracking.models.ProjectMember;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.ProjectMemberRepository;
import com.example.bug_tracking.repository.ProjectRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.ProjectMemberService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectMemberServiceImpl implements ProjectMemberService {

    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    // Add member to project
    @Override
    @Transactional
    public ProjectMemberResponseDto addMember(
            ProjectMemberRequestDto request) {

        // Find active project
        Project project = projectRepository
                .findByIdAndActiveTrue(request.getProjectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Active project not found"));

        // Find enabled user
        User user = userRepository
                .findByIdAndEnabledTrue(request.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Active user not found"));

        // Check existing membership
        var existingMember = projectMemberRepository
                .findByProjectIdAndUserId(
                        request.getProjectId(), request.getUserId());

        if (existingMember.isPresent()) {

            ProjectMember member = existingMember.get();

            // Already an active member
            if (member.isActive()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "User is already a member of this project");
            }

            // Reactivate previously removed member
            member.setActive(true);
            member.setRemovedAt(null);
            member.setProjectRole(request.getProjectRole());

            return mapToResponse(
                    projectMemberRepository.save(member));
        }

        // Create new membership
        ProjectMember member = new ProjectMember();

        member.setProject(project);
        member.setUser(user);
        member.setProjectRole(request.getProjectRole());
        member.setActive(true);
        member.setRemovedAt(null);

        ProjectMember savedMember = projectMemberRepository.save(member);

        return mapToResponse(savedMember);
    }

    // Get all active members of a project
    @Override
    public List<ProjectMemberResponseDto> getMembersByProjectId(
            Long projectId) {

        // Check project exists and is active
        projectRepository.findByIdAndActiveTrue(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Active project not found"));

        return projectMemberRepository
                .findAllByProjectIdAndActiveTrue(projectId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get member by ID
    @Override
    public ProjectMemberResponseDto getMemberById(Long id) {

        ProjectMember member = projectMemberRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Active project member not found"));

        return mapToResponse(member);
    }

    // Update member role
    @Override
    @Transactional
    public ProjectMemberResponseDto updateMemberRole(
            Long id, ProjectMemberRoleRequestDto request) {

        ProjectMember member = projectMemberRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Active project member not found"));

        member.setProjectRole(request.getProjectRole());

        ProjectMember updatedMember = projectMemberRepository.save(member);

        return mapToResponse(updatedMember);
    }

    // Soft delete member
    @Override
    @Transactional
    public void removeMember(Long id) {

        ProjectMember member = projectMemberRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Active project member not found"));

        member.setActive(false);
        member.setRemovedAt(LocalDateTime.now());

        projectMemberRepository.save(member);
    }

    // Convert Entity to Response DTO
    private ProjectMemberResponseDto mapToResponse(ProjectMember member) {

        ProjectMemberResponseDto response = new ProjectMemberResponseDto();

        response.setId(member.getId());

        response.setProjectId(member.getProject().getId());
        response.setProjectName(member.getProject().getProjectName());
        response.setProjectKey(member.getProject().getProjectKey());

        response.setUserId(member.getUser().getId());
        response.setUsername(member.getUser().getUsername());
        response.setEmail(member.getUser().getEmail());

        response.setProjectRole(member.getProjectRole());

        response.setActive(member.isActive());
        response.setRemovedAt(member.getRemovedAt());

        response.setCreatedAt(member.getCreatedAt());
        response.setUpdatedAt(member.getUpdatedAt());

        return response;
    }
}
