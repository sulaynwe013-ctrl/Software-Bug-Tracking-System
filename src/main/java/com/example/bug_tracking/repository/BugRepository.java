package com.example.bug_tracking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.bug_tracking.enums.BugStatus;
import com.example.bug_tracking.models.Bug;
import java.util.Optional;

public interface BugRepository extends JpaRepository<Bug, Long> {

        List<Bug> findAllByProjectId(Long projectId);

        List<Bug> findAllByProjectIdAndStatus(Long projectId, BugStatus status);

        // Get all active bugs
        List<Bug> findAllByActiveTrue();

        // Get active bug by ID
        Optional<Bug> findByIdAndActiveTrue(Long id);

        // Get active bugs by project ID
        List<Bug> findAllByProjectIdAndActiveTrue(Long projectId);

        // Get active bugs by project ID and status
        List<Bug> findAllByProjectIdAndStatusAndActiveTrue(
                        Long projectId, BugStatus status);

        // Get active bug by project ID and issue number
        Optional<Bug> findByProjectIdAndIssueNumberAndActiveTrue(
                        Long projectId, Integer issueNumber);

        // Check duplicate issue number within a project
        boolean existsByProjectIdAndIssueNumber(
                        Long projectId, Integer issueNumber);

        // Generate next issue number for a project
        @Query("""
                        SELECT COALESCE(MAX(b.issueNumber), 0) + 1
                        FROM Bug b
                        WHERE b.project.id = :projectId
                        """)
        Integer findNextIssueNumber(@Param("projectId") Long projectId);

        List<Bug> findAllByLabels_Id(Long labelId);

        long countByAssignee_IdAndActiveTrue(Long assigneeId);

        long countByAssignee_IdAndStatusAndActiveTrue(
                        Long assigneeId,
                        BugStatus status);

        // To get recent 5 bugs for a user
        List<Bug> findTop5ByAssignee_IdAndActiveTrueOrderByCreatedAtDesc(
                        Long assigneeId);

        // Count active bugs by project ID and status
        long countByProject_IdAndStatusAndActiveTrue(
                        Long projectId,
                        BugStatus status);

}
