package com.example.bug_tracking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.BugAttachment;

public interface BugAttachmentRepository extends JpaRepository<BugAttachment, Long> {

    List<BugAttachment> findByBug_Id(Long bugId);

    List<BugAttachment> findByBug_IdAndActiveTrue(Long bugId);

    List<BugAttachment> findByUploadedBy_Id(Long userId);

}
