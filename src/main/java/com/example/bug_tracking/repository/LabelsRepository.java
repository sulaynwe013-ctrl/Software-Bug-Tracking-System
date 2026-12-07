package com.example.bug_tracking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.Labels;

public interface LabelsRepository extends JpaRepository<Labels, Long> {

    List<Labels> findByProject_Id(Long projectId);

    Optional<Labels> findByProject_IdAndName(
            Long projectId,
            String name); 

    boolean existsByProject_IdAndName(
            Long projectId,
            String name);
}
