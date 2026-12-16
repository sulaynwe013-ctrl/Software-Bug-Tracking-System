
package com.example.bug_tracking.service.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.requestDto.ProjectMemberRequestDto;
import com.example.bug_tracking.dto.requestDto.ProjectMemberRoleRequestDto;
import com.example.bug_tracking.dto.responseDto.ProjectMemberResponseDto;
import com.example.bug_tracking.enums.ProjectRole;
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

        // Get currently authenticated user from JWT
        private User getAuthenticatedUser() {

                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                if (authentication == null
                                || !authentication.isAuthenticated()
                                || "anonymousUser".equals(authentication.getPrincipal())) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "User is not authenticated");
                }

                return userRepository.findByUsernameAndEnabledTrue(
                                authentication.getName()).orElseThrow(
                                                () -> new ResponseStatusException(
                                                                HttpStatus.NOT_FOUND,
                                                                "Authenticated user not found"));
        }

        // Check whether the current user is an active project member
        private ProjectMember getCurrentProjectMembership(Long projectId) {

                User currentUser = getAuthenticatedUser();

                ProjectMember membership = projectMemberRepository
                                .findByProjectIdAndUserId(projectId, currentUser.getId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.FORBIDDEN,
                                                "You are not a member of this project"));

                if (!membership.isActive()) {
                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "Your project membership is inactive");
                }

                return membership;
        }

        // Check whether the current user is Project Manager
        private void requireProjectManager(Long projectId) {

                ProjectMember membership = getCurrentProjectMembership(projectId);

                if (membership.getProjectRole() != ProjectRole.PROJECT_MANAGER) {
                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "Only Project Manager can perform this action");
                }
        }

        // Only allow Developer and QA Tester assignments
        private void validateAssignableRole(ProjectRole role) {

                if (role == null
                                || (role != ProjectRole.DEVELOPER
                                                && role != ProjectRole.QA_TESTER)) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Only DEVELOPER or QA_TESTER roles can be assigned");
                }
        }

        // Add member to project
        @Override
        @Transactional
        public ProjectMemberResponseDto addMember(
                        ProjectMemberRequestDto request) {

                // Find active project
                Project project = projectRepository
                                .findByIdAndActiveTrue(request.getProjectId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Active project not found"));

                // Only Project Manager can add members
                requireProjectManager(project.getId());

                // Validate assignable role
                validateAssignableRole(request.getProjectRole());

                // Find enabled user
                User user = userRepository
                                .findByIdAndEnabledTrue(request.getUserId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Active user not found"));

                // Check existing membership
                var existingMember = projectMemberRepository
                                .findByProjectIdAndUserId(
                                                project.getId(),
                                                user.getId());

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

                // Check active project
                projectRepository.findByIdAndActiveTrue(projectId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Active project not found"));

                // Only active project members can view members
                getCurrentProjectMembership(projectId);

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
                                                HttpStatus.NOT_FOUND,
                                                "Active project member not found"));

                // Only members of the same project can view this member
                getCurrentProjectMembership(member.getProject().getId());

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
                                                HttpStatus.NOT_FOUND,
                                                "Active project member not found"));

                // Only Project Manager can update roles
                requireProjectManager(member.getProject().getId());

                // Cannot assign PROJECT_MANAGER through this API
                validateAssignableRole(request.getProjectRole());

                // Protect existing Project Manager
                if (member.getProjectRole() == ProjectRole.PROJECT_MANAGER) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Project Manager role cannot be changed here");
                }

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
                                                HttpStatus.NOT_FOUND,
                                                "Active project member not found"));

                // Only Project Manager can remove members
                requireProjectManager(member.getProject().getId());

                // Protect Project Manager
                if (member.getProjectRole() == ProjectRole.PROJECT_MANAGER) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Project Manager cannot be removed");
                }

                member.setActive(false);
                member.setRemovedAt(LocalDateTime.now());

                projectMemberRepository.save(member);
        }

        // Get projects collaborated by current user
        @Override
        @Transactional(readOnly = true)
        public List<ProjectMemberResponseDto> getProjectsByUser() {

                User currentUser = getAuthenticatedUser();

                return projectMemberRepository
                                .findAllByUserIdAndActiveTrueAndProject_ActiveTrueOrderByCreatedAtDesc(
                                                currentUser.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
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
                response.setProjectDescription(
                                member.getProject().getDescription());

                return response;
        }
}
