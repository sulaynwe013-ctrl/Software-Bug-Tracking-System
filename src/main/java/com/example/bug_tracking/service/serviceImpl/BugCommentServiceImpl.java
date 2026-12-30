package com.example.bug_tracking.service.serviceImpl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.requestDto.BugCommentRequestDto;
import com.example.bug_tracking.dto.responseDto.BugCommentResponseDto;
import com.example.bug_tracking.enums.NotificationType;
import com.example.bug_tracking.models.Bug;
import com.example.bug_tracking.models.BugComment;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.BugCommentRepository;
import com.example.bug_tracking.repository.BugRepository;
import com.example.bug_tracking.repository.ProfileRepository;
import com.example.bug_tracking.repository.ProjectMemberRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.BugCommentService;
import com.example.bug_tracking.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class BugCommentServiceImpl implements BugCommentService {

        private final BugCommentRepository bugCommentRepository;
        private final BugRepository bugRepository;
        private final ProjectMemberRepository projectMemberRepository;
        private final UserRepository userRepository;
        private final ProfileRepository profileRepository;
        private final NotificationService notificationService;

        // ========================================
        // 1. Get Authenticated User
        // ========================================

        private User getAuthenticatedUser() {

                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                if (authentication == null
                                || !authentication.isAuthenticated()
                                || authentication instanceof AnonymousAuthenticationToken) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Please login first.");
                }

                return userRepository
                                .findByUsernameAndEnabledTrue(authentication.getName())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED,
                                                "Authenticated user not found."));
        }

        // ========================================
        // 2. Get Active Bug
        // ========================================

        private Bug getActiveBug(Long bugId) {

                return bugRepository.findByIdAndActiveTrue(bugId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Bug not found."));
        }

        // ========================================
        // 3. Check Project Membership
        // ========================================

        private void checkProjectMembership(Long projectId, Long userId) {

                boolean isMember = projectMemberRepository
                                .existsByProjectIdAndUserIdAndActiveTrue(
                                                projectId,
                                                userId);

                if (!isMember) {
                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "You are not an active member of this project.");
                }
        }

        // ========================================
        // 4. Create Comment
        // ========================================

        @Override
        public BugCommentResponseDto createComment(
                        Long bugId,
                        BugCommentRequestDto request) {

                User currentUser = getAuthenticatedUser();

                Bug bug = getActiveBug(bugId);

                checkProjectMembership(
                                bug.getProject().getId(),
                                currentUser.getId());

                BugComment comment = new BugComment();

                comment.setContent(request.getContent().trim());
                comment.setBug(bug);
                comment.setUser(currentUser);

                BugComment savedComment = bugCommentRepository.save(comment);

                // Notify bug reporter
                if (!currentUser.getId().equals(bug.getReporter().getId())) {

                        notificationService.createNotification(
                                        bug.getReporter().getId(),
                                        "New Bug Comment",
                                        currentUser.getFullName()
                                                        + " commented on "
                                                        + bug.getProject().getProjectKey()
                                                        + "-"
                                                        + bug.getIssueNumber(),
                                        NotificationType.BUG_COMMENTED,
                                        bug.getId(),
                                        "BUG");
                }

                // Notify assigned developer
                if (bug.getAssignee() != null
                                && !currentUser.getId().equals(bug.getAssignee().getId())
                                && !bug.getAssignee().getId().equals(bug.getReporter().getId())) {

                        notificationService.createNotification(
                                        bug.getAssignee().getId(),
                                        "New Bug Comment",
                                        currentUser.getFullName()
                                                        + " commented on "
                                                        + bug.getProject().getProjectKey()
                                                        + "-"
                                                        + bug.getIssueNumber(),
                                        NotificationType.BUG_COMMENTED,
                                        bug.getId(),
                                        "BUG");
                }

                return mapToResponse(savedComment);
        }

        // ========================================
        // 5. Get Comments By Bug ID
        // ========================================

        @Override
        @Transactional(readOnly = true)
        public List<BugCommentResponseDto> getCommentsByBugId(Long bugId) {

                User currentUser = getAuthenticatedUser();

                Bug bug = getActiveBug(bugId);

                checkProjectMembership(
                                bug.getProject().getId(),
                                currentUser.getId());

                return bugCommentRepository
                                .findByBug_IdOrderByCreatedAtAsc(bugId)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // ========================================
        // 6. Update Comment
        // ========================================

        @Override
        public BugCommentResponseDto updateComment(
                        Long commentId,
                        BugCommentRequestDto request) {

                User currentUser = getAuthenticatedUser();

                BugComment comment = bugCommentRepository.findById(commentId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Comment not found."));

                Bug bug = getActiveBug(comment.getBug().getId());

                checkProjectMembership(
                                bug.getProject().getId(),
                                currentUser.getId());

                if (!comment.getUser().getId().equals(currentUser.getId())) {

                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "You can only update your own comments.");
                }

                comment.setContent(request.getContent().trim());

                BugComment updatedComment = bugCommentRepository.save(comment);

                return mapToResponse(updatedComment);
        }

        // ========================================
        // 7. Delete Comment
        // ========================================

        @Override
        public void deleteComment(Long commentId) {

                User currentUser = getAuthenticatedUser();

                BugComment comment = bugCommentRepository.findById(commentId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Comment not found."));

                Bug bug = getActiveBug(comment.getBug().getId());

                checkProjectMembership(
                                bug.getProject().getId(),
                                currentUser.getId());

                if (!comment.getUser().getId().equals(currentUser.getId())) {

                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "You can only delete your own comments.");
                }

                bugCommentRepository.delete(comment);
        }

        // ========================================
        // 8. Map Entity To Response DTO
        // ========================================

        private BugCommentResponseDto mapToResponse(BugComment comment) {

                return BugCommentResponseDto.builder()
                                .id(comment.getId())
                                .content(comment.getContent())
                                .userId(comment.getUser().getId())
                                .username(comment.getUser().getUsername())

                                .profileImage(
                                                profileRepository.findByUserId(comment.getUser().getId())
                                                                .map(profile -> profile.getProfileImage())
                                                                .orElse(null))

                                .createdAt(comment.getCreatedAt())
                                .updatedAt(comment.getUpdatedAt())
                                .build();
        }
}
