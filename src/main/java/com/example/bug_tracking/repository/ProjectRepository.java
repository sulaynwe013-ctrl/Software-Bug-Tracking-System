package com.example.bug_tracking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByActiveTrue();

    Optional<Project> findByIdAndActiveTrue(Long id);

    Optional<Project> findByProjectKeyAndActiveTrue(String projectKey);

    boolean existsByProjectKey(String projectKey);

    boolean existsByProjectKeyAndIdNot(String projectKey, Long id);

}
