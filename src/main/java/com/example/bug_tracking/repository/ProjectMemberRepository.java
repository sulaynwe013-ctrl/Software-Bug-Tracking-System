package com.example.bug_tracking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.ProjectMember;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

        List<ProjectMember> findAllByProjectIdAndActiveTrue(Long projectId);

        Optional<ProjectMember> findByIdAndActiveTrue(Long id);

        Optional<ProjectMember> findByProjectIdAndUserId(
                        Long projectId, Long userId);

        // To check project members
        boolean existsByProjectIdAndUserIdAndActiveTrue(
                        Long projectId, Long userId);
}
