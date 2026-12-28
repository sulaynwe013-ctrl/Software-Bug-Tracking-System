package com.example.bug_tracking.service;

import java.util.List;

import com.example.bug_tracking.dto.requestDto.BugCommentRequestDto;
import com.example.bug_tracking.dto.responseDto.BugCommentResponseDto;

public interface BugCommentService {

    BugCommentResponseDto createComment(
            Long bugId,
            BugCommentRequestDto request);

    List<BugCommentResponseDto> getCommentsByBugId(Long bugId);

    BugCommentResponseDto updateComment(
            Long commentId,
            BugCommentRequestDto request);

    void deleteComment(Long commentId);
}