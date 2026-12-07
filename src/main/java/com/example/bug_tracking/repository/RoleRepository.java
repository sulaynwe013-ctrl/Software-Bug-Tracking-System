package com.example.bug_tracking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRoleName(String roleName);

    // Check duplicate role name
    boolean existsByRoleName(String roleName);

    // Check duplicate role name when updating
    boolean existsByRoleNameAndIdNot(String roleName, Long id);
}
