
package com.example.bug_tracking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.bug_tracking.enums.ProjectStatus;
import com.example.bug_tracking.models.ProjectMember;
import com.example.bug_tracking.models.User;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

        long countByUserIdAndActiveTrue(Long userId);

        List<ProjectMember> findAllByProjectIdAndActiveTrue(Long projectId);

        Optional<ProjectMember> findByIdAndActiveTrue(Long id);

        Optional<ProjectMember> findByProjectIdAndUserId(
                        Long projectId, Long userId);

        // To check active project members
        boolean existsByProjectIdAndUserIdAndActiveTrue(
                        Long projectId, Long userId);

        // Get all projects collaborated by current user (ACTIVE + COMPLETED)
        List<ProjectMember> findAllByUserIdAndActiveTrueOrderByCreatedAtDesc(
                        Long userId);

        // Count active memberships in projects with the specified status
        long countByUserIdAndActiveTrueAndProject_Status(
                        Long userId, ProjectStatus status);

        // Get the most recent 5 projects (ACTIVE + COMPLETED)
        List<ProjectMember> findTop5ByUserIdAndActiveTrueOrderByCreatedAtDesc(
                        Long userId);

        Optional<ProjectMember> findByProjectIdAndUserIdAndActiveTrue(
                        Long projectId, Long userId);

        @Query("""
                        SELECT DISTINCT pm.user
                        FROM ProjectMember pm
                        WHERE pm.project.id IN (
                            SELECT myMembership.project.id
                            FROM ProjectMember myMembership
                            WHERE myMembership.user.id = :userId
                        )
                        AND pm.user.id <> :userId
                        AND pm.user.enabled = true
                        ORDER BY pm.user.username ASC
                        """)
        List<User> findAllCollaboratorsByUserId(@Param("userId") Long userId);

        // Get all project contributions by user ID (including past projects)
        List<ProjectMember> findAllByUserIdOrderByCreatedAtDesc(Long userId);
}
