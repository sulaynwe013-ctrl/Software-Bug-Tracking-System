package com.example.bug_tracking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.BugLabel;

public interface BugLabelRepository extends JpaRepository<BugLabel, Long> {

    List<BugLabel> findByBug_Id(Long bugId);

    List<BugLabel> findByLabel_Id(Long labelId);

    boolean existsByBug_IdAndLabel_Id(
            Long bugId,
            Long labelId);

}
