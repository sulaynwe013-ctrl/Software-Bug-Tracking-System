package com.example.bug_tracking.service.serviceImpl;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.requestDto.BugAttachmentDownloadDto;
import com.example.bug_tracking.dto.responseDto.BugAttachmentResponseDto;
import com.example.bug_tracking.models.Bug;
import com.example.bug_tracking.models.BugAttachment;
import com.example.bug_tracking.models.Profile;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.BugAttachmentRepository;
import com.example.bug_tracking.repository.BugRepository;
import com.example.bug_tracking.repository.ProfileRepository;
import com.example.bug_tracking.repository.ProjectMemberRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.BugAttachmentService;
import com.example.bug_tracking.service.FileStorageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BugAttachmentServiceImpl implements BugAttachmentService {

    private final BugAttachmentRepository bugAttachmentRepository;
    private final BugRepository bugRepository;
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final FileStorageService fileStorageService;

    // Get currently authenticated user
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
                        HttpStatus.NOT_FOUND,
                        "Authenticated user not found."));
    }

    // Get active bug
    private Bug getActiveBug(Long bugId) {

        return bugRepository.findByIdAndActiveTrue(bugId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Bug not found."));
    }

    // Validate project membership
    private void validateProjectMembership(Long projectId, Long userId) {

        boolean isMember = projectMemberRepository
                .existsByProjectIdAndUserIdAndActiveTrue(projectId, userId);

        if (!isMember) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a member of this project.");
        }
    }

    // Get active attachment
    private BugAttachment getActiveAttachment(Long attachmentId) {

        BugAttachment attachment = bugAttachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Attachment not found."));

        if (!attachment.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Attachment not found.");
        }

        return attachment;
    }

    // Upload attachment
    @Override
    @Transactional
    public BugAttachmentResponseDto uploadAttachment(
            Long bugId, MultipartFile file) {

        User currentUser = getAuthenticatedUser();

        Bug bug = getActiveBug(bugId);

        validateProjectMembership(
                bug.getProject().getId(),
                currentUser.getId());

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a file to upload.");
        }

        String filePath = fileStorageService.storeFile(file, bugId);

        try {
            BugAttachment attachment = new BugAttachment();

            attachment.setFileName(file.getOriginalFilename());
            attachment.setFilePath(filePath);
            attachment.setContentType(file.getContentType());
            attachment.setFileSizeBytes(file.getSize());
            attachment.setBug(bug);
            attachment.setUploadedBy(currentUser);
            attachment.setActive(true);

            BugAttachment savedAttachment = bugAttachmentRepository.save(attachment);

            return mapToResponse(savedAttachment);

        } catch (RuntimeException e) {

            // Remove stored file if database saving fails
            fileStorageService.deleteFile(filePath);

            throw e;
        }
    }

    // Get attachments by bug ID
    @Override
    @Transactional(readOnly = true)
    public List<BugAttachmentResponseDto> getAttachmentsByBugId(Long bugId) {

        User currentUser = getAuthenticatedUser();

        Bug bug = getActiveBug(bugId);

        validateProjectMembership(
                bug.getProject().getId(),
                currentUser.getId());

        return bugAttachmentRepository.findByBug_IdAndActiveTrue(bugId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Download attachment
    @Override
    @Transactional(readOnly = true)
    public BugAttachmentDownloadDto downloadAttachment(Long attachmentId) {

        User currentUser = getAuthenticatedUser();

        BugAttachment attachment = getActiveAttachment(attachmentId);

        validateProjectMembership(
                attachment.getBug().getProject().getId(),
                currentUser.getId());

        byte[] fileContent = fileStorageService.loadFile(
                attachment.getFilePath());

        String contentType = attachment.getContentType() != null
                ? attachment.getContentType()
                : "application/octet-stream";

        return new BugAttachmentDownloadDto(
                attachment.getFileName(),
                contentType,
                fileContent);
    }

    // Delete attachment
    @Override
    @Transactional
    public void deleteAttachment(Long attachmentId) {

        User currentUser = getAuthenticatedUser();

        BugAttachment attachment = getActiveAttachment(attachmentId);

        validateProjectMembership(
                attachment.getBug().getProject().getId(),
                currentUser.getId());

        // Only the user who uploaded the attachment can delete it
        if (!attachment.getUploadedBy().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only delete your own attachments.");
        }

        // Soft delete the database record
        attachment.setActive(false);
        bugAttachmentRepository.save(attachment);

        // Delete the physical file
        fileStorageService.deleteFile(attachment.getFilePath());
    }

    // Map entity to response DTO
    private BugAttachmentResponseDto mapToResponse(BugAttachment attachment) {

        User uploader = attachment.getUploadedBy();

        String profileImage = profileRepository
                .findByUserId(uploader.getId())
                .map(Profile::getProfileImage)
                .orElse(null);

        return BugAttachmentResponseDto.builder()
                .id(attachment.getId())
                .fileName(attachment.getFileName())
                .contentType(attachment.getContentType())
                .fileSizeBytes(attachment.getFileSizeBytes())
                .uploadedById(uploader.getId())
                .username(uploader.getUsername())
                .profileImage(profileImage)
                .uploadedAt(attachment.getCreatedAt())
                .build();
    }
}