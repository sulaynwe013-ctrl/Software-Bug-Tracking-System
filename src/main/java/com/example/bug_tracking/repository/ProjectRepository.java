package com.example.bug_tracking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.enums.ProjectStatus;
import com.example.bug_tracking.models.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByIdAndStatus(Long id, ProjectStatus status);

    Optional<Project> findByProjectKeyAndStatus(
            String projectKey, ProjectStatus status);

    boolean existsByProjectKey(String projectKey);

    boolean existsByProjectKeyAndIdNot(String projectKey, Long id);

    List<Project> findAllByStatus(ProjectStatus status);

}