
package com.example.bug_tracking.service.serviceImpl;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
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
import com.example.bug_tracking.models.Bug;
import com.example.bug_tracking.models.Labels;
import com.example.bug_tracking.models.Project;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.BugRepository;
import com.example.bug_tracking.repository.LabelsRepository;
import com.example.bug_tracking.repository.ProjectMemberRepository;
import com.example.bug_tracking.repository.ProjectRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.BugService;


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
       

        // CREATE BUG
        @Override
        public BugResponseDto createBug(BugRequestDto request) {

                // 1. Check whether the project exists and is active
                Project project = projectRepository
                                .findByIdAndActiveTrue(request.getProjectId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Project not found or inactive"));

                // 2. Find reporter
                User reporter = userRepository
                                .findByIdAndEnabledTrue(request.getReporterId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Reporter not found or disabled"));

                // 3. Validate reporter membership
                validateProjectMembership(project.getId(), reporter.getId(),
                                "Reporter");

                // 4. Generate next issue number
                Integer nextIssueNumber = bugRepository.findNextIssueNumber(project.getId());

                // 5. Create Bug
                Bug bug = new Bug();

                bug.setIssueNumber(nextIssueNumber);
                bug.setTitle(request.getTitle());
                bug.setDescription(request.getDescription());
                bug.setStepsToReproduce(request.getStepsToReproduce());
                bug.setExpectedResult(request.getExpectedResult());
                bug.setActualResult(request.getActualResult());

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

                        validateProjectMembership(project.getId(), assignee.getId(),
                                        "Assignee");

                        bug.setAssignee(assignee);
                }

                // 8. Find and assign labels if provided
                if (request.getLabelIds() != null && !request.getLabelIds().isEmpty()) {

                        List<Labels> labels = labelRepository
                                        .findAllByIdIn(request.getLabelIds());

                        // Check whether all requested labels exist
                        if (labels.size() != request.getLabelIds().size()) {
                                throw new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "One or more labels not found");
                        }

                        bug.setLabels(new HashSet<>(labels));
                }

                bug.setActive(true);

                // 8. Save and return
                Bug savedBug = bugRepository.save(bug);

                return mapToResponse(savedBug);
        }

        // GET ALL ACTIVE BUGS
        @Override
        @Transactional(readOnly = true)
        public List<BugResponseDto> getAllBugs() {

                return bugRepository.findAllByActiveTrue()
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // GET BUG BY ID
        @Override
        @Transactional(readOnly = true)
        public BugResponseDto getBugById(Long id) {

                Bug bug = bugRepository.findByIdAndActiveTrue(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Bug not found"));

                return mapToResponse(bug);
        }

        // GET BUGS BY PROJECT
        @Override
        @Transactional(readOnly = true)
        public List<BugResponseDto> getBugsByProjectId(Long projectId) {

                projectRepository.findByIdAndActiveTrue(projectId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Project not found or inactive"));

                return bugRepository.findAllByProjectIdAndActiveTrue(projectId)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // GET BUGS BY PROJECT AND STATUS
        @Override
        @Transactional(readOnly = true)
        public List<BugResponseDto> getBugsByProjectAndStatus(
                        Long projectId, BugStatus status) {

                projectRepository.findByIdAndActiveTrue(projectId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Project not found or inactive"));

                return bugRepository
                                .findAllByProjectIdAndStatusAndActiveTrue(projectId, status)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // UPDATE BUG
        @Override
        public BugResponseDto updateBug(Long id, BugRequestDto request) {

                Bug bug = bugRepository.findByIdAndActiveTrue(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Bug not found"));

                // 1. Do not allow moving bug to another project
                if (!bug.getProject().getId().equals(request.getProjectId())) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "A bug cannot be moved to another project");
                }

                Long projectId = bug.getProject().getId();

                // 2. Find reporter
                User reporter = userRepository
                                .findByIdAndEnabledTrue(request.getReporterId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Reporter not found or disabled"));

                // 3. Validate reporter membership
                validateProjectMembership(projectId, reporter.getId(),
                                "Reporter");

                // 4. Update bug details
                bug.setTitle(request.getTitle());
                bug.setDescription(request.getDescription());
                bug.setStepsToReproduce(request.getStepsToReproduce());
                bug.setExpectedResult(request.getExpectedResult());
                bug.setActualResult(request.getActualResult());

                if (request.getStatus() != null) {
                        bug.setStatus(request.getStatus());
                }

                if (request.getPriority() != null) {
                        bug.setPriority(request.getPriority());
                }

                if (request.getSeverity() != null) {
                        bug.setSeverity(request.getSeverity());
                }

                bug.setReporter(reporter);

                // 5. Update assignee
                if (request.getAssigneeId() != null) {

                        User assignee = userRepository
                                        .findByIdAndEnabledTrue(request.getAssigneeId())
                                        .orElseThrow(() -> new ResponseStatusException(
                                                        HttpStatus.NOT_FOUND,
                                                        "Assignee not found or disabled"));

                        // Validate assignee membership
                        validateProjectMembership(projectId, assignee.getId(),
                                        "Assignee");

                        bug.setAssignee(assignee);

                } else {
                        bug.setAssignee(null);
                }

                // 6. Keep original issue number and project
                Bug updatedBug = bugRepository.save(bug);

                return mapToResponse(updatedBug);
        }

        // UPDATE BUG STATUS
        @Override
        public BugResponseDto updateBugStatus(
                        Long id, BugStatusRequestDto request) {

                Bug bug = bugRepository.findByIdAndActiveTrue(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Bug not found"));

                bug.setStatus(request.getStatus());

                Bug updatedBug = bugRepository.save(bug);

                return mapToResponse(updatedBug);
        }

        // SOFT DELETE BUG
        @Override
        public void deleteBug(Long id) {

                Bug bug = bugRepository.findByIdAndActiveTrue(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Bug not found"));

                bug.setActive(false);

                bugRepository.save(bug);
        }

        // VALIDATE PROJECT MEMBERSHIP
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

        // MAP ENTITY TO RESPONSE DTO
        private BugResponseDto mapToResponse(Bug bug) {

                BugResponseDto response = new BugResponseDto();

                response.setId(bug.getId());
                response.setIssueNumber(bug.getIssueNumber());
                response.setTitle(bug.getTitle());
                response.setDescription(bug.getDescription());
                response.setStepsToReproduce(bug.getStepsToReproduce());
                response.setExpectedResult(bug.getExpectedResult());
                response.setActualResult(bug.getActualResult());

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
                                                .collect(Collectors.toList()));

                response.setActive(bug.isActive());
                response.setCreatedAt(bug.getCreatedAt());
                response.setUpdatedAt(bug.getUpdatedAt());

                return response;
        }
}
