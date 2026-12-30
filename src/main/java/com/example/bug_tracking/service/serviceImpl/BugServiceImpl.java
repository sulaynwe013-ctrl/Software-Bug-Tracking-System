
package com.example.bug_tracking.service.serviceImpl;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.requestDto.BugRequestDto;
import com.example.bug_tracking.dto.requestDto.BugStatusRequestDto;
import com.example.bug_tracking.dto.responseDto.BugResponseDto;
import com.example.bug_tracking.dto.responseDto.LabelDto;
import com.example.bug_tracking.enums.BugPriority;
import com.example.bug_tracking.enums.BugSeverity;
import com.example.bug_tracking.enums.BugStatus;
import com.example.bug_tracking.enums.NotificationType;
import com.example.bug_tracking.enums.ProjectRole;
import com.example.bug_tracking.enums.ProjectStatus;
import com.example.bug_tracking.models.Bug;
import com.example.bug_tracking.models.BugActivityLogs;
import com.example.bug_tracking.models.BugStatusHistory;
import com.example.bug_tracking.models.Labels;
import com.example.bug_tracking.models.Project;
import com.example.bug_tracking.models.ProjectMember;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.BugActivityLogsRepository;
import com.example.bug_tracking.repository.BugRepository;
import com.example.bug_tracking.repository.BugStatusHistoryRepository;
import com.example.bug_tracking.repository.LabelsRepository;
import com.example.bug_tracking.repository.ProfileRepository;
import com.example.bug_tracking.repository.ProjectMemberRepository;
import com.example.bug_tracking.repository.ProjectRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.BugService;
import com.example.bug_tracking.service.NotificationService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class BugServiceImpl implements BugService {

        private final BugRepository bugRepository;
        private final ProjectRepository projectRepository;
        private final UserRepository userRepository;
        private final ProjectMemberRepository projectMemberRepository;
        private final LabelsRepository labelRepository;
        private final BugStatusHistoryRepository bugStatusHistoryRepository;
        private final BugActivityLogsRepository bugActivityLogsRepository;
        private final ProfileRepository profileRepository;
        private final NotificationService notificationService;
        // ========================================
        // GET AUTHENTICATED USER
        // ========================================

        private User getAuthenticatedUser() {

                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                if (authentication == null ||
                                !authentication.isAuthenticated() ||
                                "anonymousUser".equals(authentication.getName())) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Please login first");
                }

                String username = authentication.getName();

                return userRepository
                                .findByUsernameAndEnabledTrue(username)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "User not found or disabled"));
        }

        // ========================================
        // CREATE BUG
        // ========================================

        @Override
        public BugResponseDto createBug(BugRequestDto request) {

                // 1. Check whether the project exists and is ACTIVE
                Project project = projectRepository
                                .findByIdAndStatus(request.getProjectId(), ProjectStatus.ACTIVE)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Project not found or not active"));

                // 2. Get authenticated reporter from JWT
                User reporter = getAuthenticatedUser();

                // 3. Validate reporter membership
                validateProjectMembership(
                                project.getId(),
                                reporter.getId(),
                                "Reporter");

                // 4. Generate next issue number
                Integer nextIssueNumber = bugRepository.findNextIssueNumber(project.getId());

                // 5. Create Bug
                Bug bug = new Bug();

                bug.setIssueNumber(nextIssueNumber);
                bug.setTitle(request.getTitle());
                bug.setDescription(request.getDescription());

                // 6. Set default values
                bug.setStatus(request.getStatus() != null
                                ? request.getStatus()
                                : BugStatus.OPEN);

                bug.setPriority(request.getPriority() != null
                                ? request.getPriority()
                                : BugPriority.MEDIUM);

                bug.setSeverity(request.getSeverity() != null
                                ? request.getSeverity()
                                : BugSeverity.MINOR);

                bug.setProject(project);
                bug.setReporter(reporter);

                // 7. Find and validate assignee if provided
                if (request.getAssigneeId() != null) {

                        User assignee = userRepository
                                        .findByIdAndEnabledTrue(request.getAssigneeId())
                                        .orElseThrow(() -> new ResponseStatusException(
                                                        HttpStatus.NOT_FOUND,
                                                        "Assignee not found or disabled"));

                        validateProjectMembership(
                                        project.getId(),
                                        assignee.getId(),
                                        "Assignee");

                        bug.setAssignee(assignee);
                }

                // 8. Find and assign labels if provided
                if (request.getLabelIds() != null && !request.getLabelIds().isEmpty()) {

                        List<Labels> labels = labelRepository
                                        .findAllByIdIn(request.getLabelIds());

                        if (labels.size() != request.getLabelIds().size()) {
                                throw new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "One or more labels not found");
                        }

                        bug.setLabels(new HashSet<>(labels));
                }

                // 9. Set Bug active
                bug.setActive(true);

                // 10. Save and return
                Bug savedBug = bugRepository.save(bug);
                // Notify assigned user
                if (savedBug.getAssignee() != null
                                && !savedBug.getAssignee().getId().equals(reporter.getId())) {

                        notificationService.createNotification(
                                        savedBug.getAssignee().getId(),
                                        "New Bug Assigned",
                                        "You have been assigned "
                                                        + savedBug.getProject().getProjectKey()
                                                        + "-"
                                                        + savedBug.getIssueNumber()
                                                        + ": "
                                                        + savedBug.getTitle(),
                                        NotificationType.BUG_ASSIGNED,
                                        savedBug.getId(),
                                        "BUG");
                }
                return mapToResponse(savedBug);
        }

        // ========================================
        // GET ALL ACTIVE BUGS
        // ========================================

        @Override
        @Transactional(readOnly = true)
        public List<BugResponseDto> getAllBugs() {

                return bugRepository.findAllByActiveTrue()
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // ========================================
        // GET BUG BY ID
        // ========================================

        @Override
        @Transactional(readOnly = true)
        public BugResponseDto getBugById(Long id) {

                Bug bug = bugRepository.findByIdAndActiveTrue(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Bug not found"));

                return mapToResponse(bug);
        }

        @Override
        @Transactional(readOnly = true)
        public List<BugResponseDto> getBugsByProjectId(Long projectId) {

                projectRepository.findById(projectId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Project not found"));
                return bugRepository.findAllByProjectId(projectId)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();

        }

        @Override
        @Transactional(readOnly = true)
        public List<BugResponseDto> getBugsByProjectAndStatus(
                        Long projectId, BugStatus status) {

                projectRepository.findById(projectId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Project not found"));

                return bugRepository
                                .findAllByProjectIdAndStatus(projectId, status)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // ========================================
        // UPDATE BUG
        // ========================================

        @Override
        public BugResponseDto updateBug(Long id, BugRequestDto request) {

                Bug bug = bugRepository.findByIdAndActiveTrue(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Bug not found"));

                // Keep previous assignee before updating
                Long previousAssigneeId = bug.getAssignee() != null
                                ? bug.getAssignee().getId()
                                : null;

                // 1. Do not allow moving bug to another project
                if (!bug.getProject().getId().equals(request.getProjectId())) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "A bug cannot be moved to another project");
                }

                Long projectId = bug.getProject().getId();

                // 2. Update bug details
                bug.setTitle(request.getTitle());
                bug.setDescription(request.getDescription());

                if (request.getStatus() != null) {
                        bug.setStatus(request.getStatus());
                }

                if (request.getPriority() != null) {
                        bug.setPriority(request.getPriority());
                }

                if (request.getSeverity() != null) {
                        bug.setSeverity(request.getSeverity());
                }

                // 3. Update assignee
                if (request.getAssigneeId() != null) {

                        User assignee = userRepository
                                        .findByIdAndEnabledTrue(request.getAssigneeId())
                                        .orElseThrow(() -> new ResponseStatusException(
                                                        HttpStatus.NOT_FOUND,
                                                        "Assignee not found or disabled"));

                        // Validate assignee membership
                        validateProjectMembership(
                                        projectId,
                                        assignee.getId(),
                                        "Assignee");

                        bug.setAssignee(assignee);

                } else {
                        bug.setAssignee(null);
                }

                // 4. Keep original reporter and issue number
                // Reporter should not change during bug update.

                // 5. Save and return
                Bug updatedBug = bugRepository.save(bug);
                // Notify new assignee only when assignment changes
                if (updatedBug.getAssignee() != null
                                && !Objects.equals(
                                                previousAssigneeId,
                                                updatedBug.getAssignee().getId())) {

                        notificationService.createNotification(
                                        updatedBug.getAssignee().getId(),
                                        "New Bug Assigned",
                                        "You have been assigned "
                                                        + updatedBug.getProject().getProjectKey()
                                                        + "-"
                                                        + updatedBug.getIssueNumber()
                                                        + ": "
                                                        + updatedBug.getTitle(),
                                        NotificationType.BUG_ASSIGNED,
                                        updatedBug.getId(),
                                        "BUG");
                }
                return mapToResponse(updatedBug);
        }

        // ========================================
        // UPDATE BUG STATUS
        // ========================================

        @Override
        public BugResponseDto updateBugStatus(
                        Long id, BugStatusRequestDto request) {

                // 1. Get authenticated user
                User currentUser = getAuthenticatedUser();

                // 2. Find active bug
                Bug bug = bugRepository.findByIdAndActiveTrue(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Bug not found"));

                // 3. Check active project membership
                ProjectMember member = projectMemberRepository
                                .findByProjectIdAndUserIdAndActiveTrue(
                                                bug.getProject().getId(),
                                                currentUser.getId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.FORBIDDEN,
                                                "You are not an active member of this project"));

                // 4. Check permission
                boolean isProjectManager = member.getProjectRole() == ProjectRole.PROJECT_MANAGER;

                boolean isAssignedDeveloper = member.getProjectRole() == ProjectRole.DEVELOPER
                                && bug.getAssignee() != null
                                && Objects.equals(
                                                bug.getAssignee().getId(),
                                                currentUser.getId());

                if (!isProjectManager && !isAssignedDeveloper) {
                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "You do not have permission to update this bug status");
                }

                // 5. Get old and new status
                BugStatus oldStatus = bug.getStatus();
                BugStatus newStatus = request.getStatus();

                // 6. Prevent updating to the same status
                if (oldStatus == newStatus) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Bug already has this status");
                }

                // 7. Validate status transition
                if (!isValidStatusTransition(oldStatus, newStatus)) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid status transition: "
                                                        + oldStatus + " to " + newStatus);
                }

                // 8. Update bug status
                bug.setStatus(newStatus);
                Bug updatedBug = bugRepository.save(bug);

                // 9. Save status history
                BugStatusHistory history = new BugStatusHistory();

                history.setOldStatus(oldStatus);
                history.setNewStatus(newStatus);
                history.setNote(
                                "Status changed from " + oldStatus + " to " + newStatus);
                history.setBug(bug);
                history.setChangedBy(currentUser);

                bugStatusHistoryRepository.save(history);
                // Notify bug reporter
                if (!currentUser.getId().equals(bug.getReporter().getId())) {

                        notificationService.createNotification(
                                        bug.getReporter().getId(),
                                        "Bug Status Updated",
                                        bug.getProject().getProjectKey()
                                                        + "-"
                                                        + bug.getIssueNumber()
                                                        + " status changed from "
                                                        + oldStatus
                                                        + " to "
                                                        + newStatus,
                                        NotificationType.BUG_STATUS_CHANGED,
                                        bug.getId(),
                                        "BUG");
                }

                // Notify assigned developer
                if (bug.getAssignee() != null
                                && !currentUser.getId().equals(bug.getAssignee().getId())
                                && !bug.getAssignee().getId().equals(bug.getReporter().getId())) {

                        notificationService.createNotification(
                                        bug.getAssignee().getId(),
                                        "Bug Status Updated",
                                        bug.getProject().getProjectKey()
                                                        + "-"
                                                        + bug.getIssueNumber()
                                                        + " status changed from "
                                                        + oldStatus
                                                        + " to "
                                                        + newStatus,
                                        NotificationType.BUG_STATUS_CHANGED,
                                        bug.getId(),
                                        "BUG");
                }

                // 10. Save activity log
                BugActivityLogs activity = new BugActivityLogs();

                activity.setActivityType("STATUS_CHANGED");
                activity.setActivityDescription(
                                "Changed status from " + oldStatus + " to " + newStatus);
                activity.setBug(bug);
                activity.setPerformedBy(currentUser);

                bugActivityLogsRepository.save(activity);

                // 11. Return updated bug
                return mapToResponse(updatedBug);
        }

        // ========================================
        // VALIDATE STATUS TRANSITION
        // ========================================

        private boolean isValidStatusTransition(
                        BugStatus oldStatus, BugStatus newStatus) {

                if (oldStatus == null || newStatus == null) {
                        return false;
                }

                return switch (oldStatus) {

                        case OPEN ->
                                newStatus == BugStatus.IN_PROGRESS;

                        case IN_PROGRESS ->
                                newStatus == BugStatus.RESOLVED;

                        case RESOLVED ->
                                newStatus == BugStatus.CLOSED;

                        case CLOSED ->
                                false;
                };
        }
        // ========================================
        // SOFT DELETE BUG
        // ========================================

        @Override
        public void deleteBug(Long id) {

                Bug bug = bugRepository.findByIdAndActiveTrue(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Bug not found"));

                bug.setActive(false);

                bugRepository.save(bug);
        }

        // ========================================
        // VALIDATE PROJECT MEMBERSHIP
        // ========================================

        private void validateProjectMembership(
                        Long projectId, Long userId, String memberType) {

                boolean isMember = projectMemberRepository
                                .existsByProjectIdAndUserIdAndActiveTrue(
                                                projectId, userId);

                if (!isMember) {
                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        memberType + " is not an active member of this project");
                }
        }

        // ========================================
        // MAP ENTITY TO RESPONSE DTO
        // ========================================

        private BugResponseDto mapToResponse(Bug bug) {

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

                response.setReporterProfileImage(
                                profileRepository.findByUserId(bug.getReporter().getId())
                                                .map(profile -> profile.getProfileImage())
                                                .orElse(null));

                if (bug.getAssignee() != null) {
                        response.setAssigneeId(bug.getAssignee().getId());
                        response.setAssigneeName(bug.getAssignee().getFullName());
                        response.setAssigneeUsername(bug.getAssignee().getUsername());

                        response.setAssigneeProfileImage(
                                        profileRepository.findByUserId(bug.getAssignee().getId())
                                                        .map(profile -> profile.getProfileImage())
                                                        .orElse(null));
                }

                response.setLabels(
                                bug.getLabels().stream()
                                                .map(label -> new LabelDto(
                                                                label.getId(),
                                                                label.getName()))
                                                .collect(Collectors.toList()));

                response.setActive(bug.isActive());
                response.setCreatedAt(bug.getCreatedAt());
                response.setUpdatedAt(bug.getUpdatedAt());

                return response;
        }
}
