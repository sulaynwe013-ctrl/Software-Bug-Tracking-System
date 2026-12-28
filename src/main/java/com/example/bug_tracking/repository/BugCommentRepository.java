package com.example.bug_tracking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.BugComment;

public interface BugCommentRepository extends JpaRepository<BugComment, Long> {

    List<BugComment> findByBug_Id(Long bugId);

    List<BugComment> findByUser_Id(Long userId);

    // Get comments by bug ID (oldest first)
    List<BugComment> findByBug_IdOrderByCreatedAtAsc(Long bugId);
}
