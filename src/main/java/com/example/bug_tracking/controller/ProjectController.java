package com.example.bug_tracking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bug_tracking.dto.requestDto.ProjectRequestDto;
import com.example.bug_tracking.dto.responseDto.ProjectResponseDto;
import com.example.bug_tracking.service.ProjectService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin(origins = {
        "http://127.0.0.1:5500",
        "http://localhost:5500"
})
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor

public class ProjectController {

    private final ProjectService projectService;

    // Create Project
    @PostMapping
    public ResponseEntity<ProjectResponseDto> createProject(
            @Valid @RequestBody ProjectRequestDto request) {

        ProjectResponseDto response = projectService.createProject(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get All Projects
    @GetMapping
    public ResponseEntity<List<ProjectResponseDto>> getAllProjects() {

        return ResponseEntity.ok(projectService.getAllProjects());
    }

    // Get Project By ID
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> getProjectById(
            @PathVariable Long id) {

        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    // Get Project By Key
    @GetMapping("/key/{projectKey}")
    public ResponseEntity<ProjectResponseDto> getProjectByKey(
            @PathVariable String projectKey) {

        return ResponseEntity.ok(projectService.getProjectByKey(projectKey));
    }

    // Update Project
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequestDto request) {

        return ResponseEntity.ok(
                projectService.updateProject(id, request));
    }

    // Deactivate Project
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateProject(
            @PathVariable Long id) {

        projectService.deactivateProject(id);

        return ResponseEntity.noContent().build();
    }
}
