
package com.example.bug_tracking.service.serviceImpl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.responseDto.BugResponseDto;
import com.example.bug_tracking.dto.responseDto.DashboardRecentResponseDto;
import com.example.bug_tracking.dto.responseDto.DashboardSummaryResponseDto;
import com.example.bug_tracking.dto.responseDto.LabelDto;
import com.example.bug_tracking.dto.responseDto.ProjectMemberResponseDto;
import com.example.bug_tracking.enums.BugStatus;
import com.example.bug_tracking.models.Bug;
import com.example.bug_tracking.models.ProjectMember;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.BugRepository;
import com.example.bug_tracking.repository.ProjectMemberRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.DashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

        private final BugRepository bugRepository;
        private final ProjectMemberRepository projectMemberRepository;
        private final UserRepository userRepository;

        @Override
        public DashboardSummaryResponseDto getSummary() {

                User currentUser = getAuthenticatedUser();

                Long userId = currentUser.getId();

                long totalProjects = projectMemberRepository
                                .countByUserIdAndActiveTrue(userId);

                long totalBugs = bugRepository.countByAssignee_IdAndActiveTrue(userId);

                long openBugs = bugRepository.countByAssignee_IdAndStatusAndActiveTrue(
                                userId,
                                BugStatus.OPEN);

                long resolvedBugs = bugRepository.countByAssignee_IdAndStatusAndActiveTrue(
                                userId,
                                BugStatus.RESOLVED);

                return new DashboardSummaryResponseDto(
                                totalProjects,
                                totalBugs,
                                openBugs,
                                resolvedBugs);
        }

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

        @Override
        public DashboardRecentResponseDto getRecent() {

                User currentUser = getAuthenticatedUser();

                Long userId = currentUser.getId();

                // Recent Projects
                List<ProjectMemberResponseDto> recentProjects = projectMemberRepository
                                .findTop5ByUserIdAndActiveTrueOrderByCreatedAtDesc(userId)
                                .stream()
                                .map(this::mapProjectMemberToResponse)
                                .toList();

                // Recent Assigned Bugs
                List<BugResponseDto> recentBugs = bugRepository
                                .findTop5ByAssignee_IdAndActiveTrueOrderByCreatedAtDesc(userId)
                                .stream()
                                .map(this::mapBugToResponse)
                                .toList();

                return new DashboardRecentResponseDto(
                                recentProjects,
                                recentBugs);
        }

        private ProjectMemberResponseDto mapProjectMemberToResponse(ProjectMember member) {

                ProjectMemberResponseDto response = new ProjectMemberResponseDto();

                response.setId(member.getId());

                response.setProjectId(member.getProject().getId());
                response.setProjectName(member.getProject().getProjectName());
                response.setProjectKey(member.getProject().getProjectKey());
                response.setProjectDescription(member.getProject().getDescription());
                response.setProjectStatus(member.getProject().getStatus());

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

        private BugResponseDto mapBugToResponse(Bug bug) {

                BugResponseDto response = new BugResponseDto();

                response.setId(bug.getId());
                response.setIssueNumber(bug.getIssueNumber());
                response.setTitle(bug.getTitle());
                response.setDescription(bug.getDescription());

                response.setStatus(bug.getStatus());
                response.setPriority(bug.getPriority());
                response.setSeverity(bug.getSeverity());

                response.setProjectId(bug.getProject().getId());
                response.setProjectName(bug.getProject().getProjectName());
                response.setProjectKey(bug.getProject().getProjectKey());

                response.setReporterId(bug.getReporter().getId());
                response.setReporterName(bug.getReporter().getFullName());
                response.setReporterUsername(bug.getReporter().getUsername());

                if (bug.getAssignee() != null) {
                        response.setAssigneeId(bug.getAssignee().getId());
                        response.setAssigneeName(bug.getAssignee().getFullName());
                        response.setAssigneeUsername(bug.getAssignee().getUsername());
                }

                response.setLabels(
                                bug.getLabels().stream()
                                                .map(label -> new LabelDto(
                                                                label.getId(),
                                                                label.getName()))
                                                .toList());

                response.setActive(bug.isActive());
                response.setCreatedAt(bug.getCreatedAt());
                response.setUpdatedAt(bug.getUpdatedAt());

                return response;
        }

}
