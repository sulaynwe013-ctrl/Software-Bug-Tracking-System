
package com.example.bug_tracking.service.serviceImpl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.requestDto.LabelRequestDto;
import com.example.bug_tracking.dto.responseDto.LabelResponseDto;
import com.example.bug_tracking.models.Bug;
import com.example.bug_tracking.models.Labels;
import com.example.bug_tracking.models.ProjectMember;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.BugRepository;
import com.example.bug_tracking.repository.LabelsRepository;
import com.example.bug_tracking.repository.ProjectMemberRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.LabelService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class LabelServiceImpl implements LabelService {

    private final LabelsRepository labelsRepository;
    private final BugRepository bugRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;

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

    // Get current user's active project IDs
    private Set<Long> getCurrentUserProjectIds() {

        User currentUser = getAuthenticatedUser();

        List<ProjectMember> memberships = projectMemberRepository
                .findAllByUserIdAndActiveTrueOrderByCreatedAtDesc(
                        currentUser.getId());

        return memberships.stream()
                .map(membership -> membership.getProject().getId())
                .collect(Collectors.toSet());
    }

    // Create Label
    @Override
    public LabelResponseDto createLabel(LabelRequestDto request) {

        String name = request.getName().trim();

        if (labelsRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Label name already exists");
        }

        Labels label = new Labels();
        label.setName(name);

        Labels savedLabel = labelsRepository.save(label);

        return mapToResponse(savedLabel);
    }

    // Get All Labels
    @Override
    @Transactional(readOnly = true)
    public List<LabelResponseDto> getAllLabels() {

        Set<Long> userProjectIds = getCurrentUserProjectIds();

        return labelsRepository.findAllByOrderByIdAsc()
                .stream()
                .map(label -> mapToResponse(label, userProjectIds))
                .toList();
    }

    // Get Label By ID
    @Override
    @Transactional(readOnly = true)
    public LabelResponseDto getLabelById(Long id) {

        Labels label = findLabelById(id);

        Set<Long> userProjectIds = getCurrentUserProjectIds();

        return mapToResponse(label, userProjectIds);
    }

    // Update Label
    @Override
    public LabelResponseDto updateLabel(
            Long id, LabelRequestDto request) {

        Labels label = findLabelById(id);

        String name = request.getName().trim();

        if (labelsRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Label name already exists");
        }

        label.setName(name);

        Labels updatedLabel = labelsRepository.save(label);

        return mapToResponse(updatedLabel);
    }

    // Delete Label
    @Override
    public void deleteLabel(Long id) {

        Labels label = findLabelById(id);

        // Find all bugs using this label
        List<Bug> bugs = bugRepository.findAllByLabels_Id(id);

        // Remove label from each bug
        for (Bug bug : bugs) {
            bug.getLabels().removeIf(
                    existingLabel -> existingLabel.getId().equals(id));
        }

        // Save updated bug relationships
        bugRepository.saveAll(bugs);

        // Delete label
        labelsRepository.delete(label);
    }

    // Find Label By ID
    private Labels findLabelById(Long id) {

        return labelsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Label not found with ID: " + id));
    }

    // Convert Entity to Response DTO with project membership filtering
    private LabelResponseDto mapToResponse(
            Labels label, Set<Long> userProjectIds) {

        LabelResponseDto response = new LabelResponseDto();

        response.setId(label.getId());
        response.setName(label.getName());

        List<Long> bugIds = label.getBugs()
                .stream()
                .filter(Bug::isActive)
                .filter(bug -> bug.getProject() != null
                        && userProjectIds.contains(bug.getProject().getId()))
                .map(Bug::getId)
                .sorted()
                .toList();

        response.setBugIds(bugIds);
        response.setBugCount(bugIds.size());

        return response;
    }

    // Original mapping for Create and Update responses
    private LabelResponseDto mapToResponse(Labels label) {

        LabelResponseDto response = new LabelResponseDto();

        response.setId(label.getId());
        response.setName(label.getName());

        List<Long> bugIds = label.getBugs()
                .stream()
                .map(Bug::getId)
                .sorted()
                .toList();

        response.setBugIds(bugIds);
        response.setBugCount(bugIds.size());

        return response;
    }
}
