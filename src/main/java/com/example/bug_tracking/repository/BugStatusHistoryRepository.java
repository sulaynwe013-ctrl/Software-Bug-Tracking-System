package com.example.bug_tracking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.BugStatusHistory;

public interface BugStatusHistoryRepository extends JpaRepository<BugStatusHistory, Long> {

    List<BugStatusHistory> findByBug_Id(Long bugId);

    List<BugStatusHistory> findByChangedBy_Id(Long userId);
}
