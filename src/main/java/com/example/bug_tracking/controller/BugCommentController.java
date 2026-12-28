package com.example.bug_tracking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bug_tracking.dto.requestDto.BugCommentRequestDto;
import com.example.bug_tracking.dto.responseDto.BugCommentResponseDto;
import com.example.bug_tracking.service.BugCommentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bug-comments")
@RequiredArgsConstructor
@CrossOrigin(origins = {
        "http://127.0.0.1:5500",
        "http://localhost:5500"
})
public class BugCommentController {

    private final BugCommentService bugCommentService;

    // Create Comment
    @PostMapping("/bug/{bugId}")
    public ResponseEntity<BugCommentResponseDto> createComment(
            @PathVariable Long bugId,
            @Valid @RequestBody BugCommentRequestDto request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bugCommentService.createComment(bugId, request));
    }

    // Get Comments By Bug ID
    @GetMapping("/bug/{bugId}")
    public ResponseEntity<List<BugCommentResponseDto>> getCommentsByBugId(
            @PathVariable Long bugId) {

        return ResponseEntity.ok(
                bugCommentService.getCommentsByBugId(bugId));
    }

    // Update Comment
    @PutMapping("/{commentId}")
    public ResponseEntity<BugCommentResponseDto> updateComment(
            @PathVariable Long commentId,
            @Valid @RequestBody BugCommentRequestDto request) {

        return ResponseEntity.ok(
                bugCommentService.updateComment(commentId, request));
    }

    // Delete Comment
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long commentId) {

        bugCommentService.deleteComment(commentId);

        return ResponseEntity.noContent().build();
    }
}
