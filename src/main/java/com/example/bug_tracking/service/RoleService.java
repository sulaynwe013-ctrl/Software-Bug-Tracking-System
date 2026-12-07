package com.example.bug_tracking.service;

import java.util.List;

import com.example.bug_tracking.models.Role;

public interface RoleService {
    // Create
    Role createRole(Role role);

    // Read
    List<Role> getAllRoles();

    Role getRoleById(Long id);

    // Update
    Role updateRole(Long id, Role role);

    // Delete
    void deleteRole(Long id);
}
