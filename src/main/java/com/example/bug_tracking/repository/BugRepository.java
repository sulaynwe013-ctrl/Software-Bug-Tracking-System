package com.example.bug_tracking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.enums.BugStatus;
import com.example.bug_tracking.models.Bug;
import java.util.Optional;

public interface BugRepository extends JpaRepository<Bug, Long> {

    List<Bug> findByProject_Id(Long projectId);

    List<Bug> findByAssignee_Id(Long userId);

    List<Bug> findByReporter_Id(Long userId);

    List<Bug> findByProject_IdAndStatus(
            Long projectId,
            BugStatus status);

    Optional<Bug> findByProject_IdAndIssueNumber(
            Long projectId,
            Integer issueNumber);

    long countByProject_Id(Long projectId);

    long countByProject_IdAndStatus(
            Long projectId,
            BugStatus status);
}
 