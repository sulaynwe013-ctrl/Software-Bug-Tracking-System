package com.example.bug_tracking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bug_tracking.dto.requestDto.ProjectMemberRequestDto;
import com.example.bug_tracking.dto.requestDto.ProjectMemberRoleRequestDto;
import com.example.bug_tracking.dto.responseDto.ProfileResponseDto;
import com.example.bug_tracking.dto.responseDto.ProjectMemberResponseDto;
import com.example.bug_tracking.service.ProjectMemberService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/project-members")
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;

    public ProjectMemberController(
            ProjectMemberService projectMemberService) {
        this.projectMemberService = projectMemberService;
    }

    // Add member
    @PostMapping
    public ResponseEntity<ProjectMemberResponseDto> addMember(
            @Valid @RequestBody ProjectMemberRequestDto request) {

        ProjectMemberResponseDto response = projectMemberService.addMember(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all members by project ID
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<ProjectMemberResponseDto>> getMembersByProjectId(
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                projectMemberService.getMembersByProjectId(projectId));
    }

    // Get current user's collaborated projects
    @GetMapping("/my-projects")
    public ResponseEntity<List<ProjectMemberResponseDto>> getProjectsByUser() {

        return ResponseEntity.ok(
                projectMemberService.getProjectsByUser());
    }

    // Get all users who have collaborated with current user
    @GetMapping("/collaborators")
    public ResponseEntity<List<ProfileResponseDto>> getCollaborators() {

        return ResponseEntity.ok(
                projectMemberService.getCollaborators());
    }

    // Get member by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProjectMemberResponseDto> getMemberById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                projectMemberService.getMemberById(id));
    }

    // Update member role
    @PatchMapping("/{id}/role")
    public ResponseEntity<ProjectMemberResponseDto> updateMemberRole(
            @PathVariable Long id,
            @Valid @RequestBody ProjectMemberRoleRequestDto request) {

        return ResponseEntity.ok(
                projectMemberService.updateMemberRole(id, request));
    }

    // Remove member (Soft Delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeMember(@PathVariable Long id) {

        projectMemberService.removeMember(id);

        return ResponseEntity.noContent().build();

    }

    // Get another user's project contributions
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ProjectMemberResponseDto>> getProjectsByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                projectMemberService.getProjectsByUserId(userId));
    }
}