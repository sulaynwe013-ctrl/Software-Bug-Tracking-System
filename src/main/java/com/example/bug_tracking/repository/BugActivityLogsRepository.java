package com.example.bug_tracking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.BugActivityLogs;

public interface BugActivityLogsRepository extends JpaRepository<BugActivityLogs, Long> {

    List<BugActivityLogs> findByBug_Id(Long bugId);

    List<BugActivityLogs> findByPerformedBy_Id(Long userId);

}
