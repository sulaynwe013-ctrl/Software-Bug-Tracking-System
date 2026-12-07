package com.example.bug_tracking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.BugWatcher;

public interface BugWatcherRepository extends JpaRepository<BugWatcher, Long> {

    List<BugWatcher> findByBug_Id(Long bugId);

    List<BugWatcher> findByUser_Id(Long userId);

    boolean existsByBug_IdAndUser_Id(
            Long bugId,
            Long userId);
}
