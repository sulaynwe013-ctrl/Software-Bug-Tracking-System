package com.example.bug_tracking.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.example.bug_tracking.dto.requestDto.BugAttachmentDownloadDto;
import com.example.bug_tracking.dto.responseDto.BugAttachmentResponseDto;

public interface BugAttachmentService {

    BugAttachmentResponseDto uploadAttachment(Long bugId, MultipartFile file);

    List<BugAttachmentResponseDto> getAttachmentsByBugId(Long bugId);

    BugAttachmentDownloadDto downloadAttachment(Long attachmentId);

    void deleteAttachment(Long attachmentId);
}