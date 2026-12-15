
package com.example.bug_tracking.service.serviceImpl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.requestDto.ProjectRequestDto;
import com.example.bug_tracking.dto.responseDto.ProjectResponseDto;
import com.example.bug_tracking.models.Project;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.ProjectRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.ProjectService;
import com.example.bug_tracking.enums.ProjectRole;
import com.example.bug_tracking.models.ProjectMember;
import com.example.bug_tracking.repository.ProjectMemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;

    // Get currently authenticated user
    private User getAuthenticatedUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated");
        }

        String username = authentication.getName();

        return userRepository.findByUsernameAndEnabledTrue(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Authenticated user not found"));
    }

    // Create Project
    @Override
    @Transactional
    public ProjectResponseDto createProject(ProjectRequestDto request) {

        // Check duplicate project key
        if (projectRepository.existsByProjectKey(request.getProjectKey())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Project key already exists");
        }

        // Get authenticated user from JWT
        User creator = getAuthenticatedUser();

        // Create Project
        Project project = new Project();

        project.setProjectName(request.getProjectName());
        project.setProjectKey(request.getProjectKey());
        project.setDescription(request.getDescription());
        project.setCreatedBy(creator);

        Project savedProject = projectRepository.save(project);

        // Automatically assign creator as Project Manager
        ProjectMember projectMember = new ProjectMember();

        projectMember.setProject(savedProject);
        projectMember.setUser(creator);
        projectMember.setProjectRole(ProjectRole.PROJECT_MANAGER);
        projectMember.setActive(true);

        projectMemberRepository.save(projectMember);

        return mapToResponse(savedProject);
    }

    // Get ALl Projects
    @Override
    public List<ProjectResponseDto> getAllProjects() {

        return projectRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Project By ID
    @Override
    public ProjectResponseDto getProjectById(Long id) {

        Project project = projectRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active project not found with ID: " + id));

        return mapToResponse(project);
    }

    // Get Project By Key
    @Override
    public ProjectResponseDto getProjectByKey(String projectKey) {

        Project project = projectRepository.findByProjectKeyAndActiveTrue(projectKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active project not found with key: " + projectKey));

        return mapToResponse(project);
    }

    // Update Project
    @Override
    @Transactional
    public ProjectResponseDto updateProject(Long id, ProjectRequestDto request) {

        Project existingProject = projectRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active project not found with ID: " + id));

        // Check duplicate project key
        if (projectRepository.existsByProjectKeyAndIdNot(
                request.getProjectKey(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Project key already exists");
        }

        existingProject.setProjectName(request.getProjectName());
        existingProject.setProjectKey(request.getProjectKey());
        existingProject.setDescription(request.getDescription());

        // Do not change the original project creator during update

        Project updatedProject = projectRepository.save(existingProject);

        return mapToResponse(updatedProject);
    }

    // Deactivate Project
    @Override
    @Transactional
    public void deactivateProject(Long id) {

        Project existingProject = projectRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active project not found with ID: " + id));

        existingProject.setActive(false);

        projectRepository.save(existingProject);
    }

    // Convert Entity to Response DTO
    private ProjectResponseDto mapToResponse(Project project) {

        ProjectResponseDto response = new ProjectResponseDto();

        response.setId(project.getId());
        response.setProjectName(project.getProjectName());
        response.setProjectKey(project.getProjectKey());
        response.setDescription(project.getDescription());
        response.setActive(project.isActive());

        response.setCreatedById(project.getCreatedBy().getId());
        response.setCreatedByName(project.getCreatedBy().getFullName());

        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());

        return response;
    }
}
