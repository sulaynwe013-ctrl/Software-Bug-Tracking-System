package com.example.bug_tracking.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.bug_tracking.dto.requestDto.BugAttachmentDownloadDto;
import com.example.bug_tracking.dto.responseDto.BugAttachmentResponseDto;
import com.example.bug_tracking.service.BugAttachmentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bug-attachments")
@RequiredArgsConstructor
@CrossOrigin(origins = {
        "http://127.0.0.1:5500",
        "http://localhost:5500"
})
public class BugAttachmentController {

    private final BugAttachmentService bugAttachmentService;

    // Upload attachment
    @PostMapping(value = "/bug/{bugId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BugAttachmentResponseDto> uploadAttachment(
            @PathVariable Long bugId,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bugAttachmentService.uploadAttachment(bugId, file));
    }

    // Get attachments by bug ID
    @GetMapping("/bug/{bugId}")
    public ResponseEntity<List<BugAttachmentResponseDto>> getAttachmentsByBugId(
            @PathVariable Long bugId) {

        return ResponseEntity.ok(
                bugAttachmentService.getAttachmentsByBugId(bugId));
    }

    // Download attachment
    @GetMapping("/{attachmentId}/download")
    public ResponseEntity<byte[]> downloadAttachment(
            @PathVariable Long attachmentId) {

        BugAttachmentDownloadDto attachment = bugAttachmentService.downloadAttachment(attachmentId);

        String encodedFileName = URLEncoder.encode(
                attachment.getFileName(),
                StandardCharsets.UTF_8).replace("+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        attachment.getContentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedFileName)
                .body(attachment.getFileContent());
    }

    // Delete attachment
    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(
            @PathVariable Long attachmentId) {

        bugAttachmentService.deleteAttachment(attachmentId);

        return ResponseEntity.noContent().build();
    }
}
