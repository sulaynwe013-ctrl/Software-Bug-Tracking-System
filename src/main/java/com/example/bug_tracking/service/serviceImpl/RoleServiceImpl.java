package com.example.bug_tracking.service.serviceImpl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.models.Role;
import com.example.bug_tracking.repository.RoleRepository;
import com.example.bug_tracking.service.RoleService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    // Create Role
    @Override
    @Transactional
    public Role createRole(Role role) {

        if (roleRepository.existsByRoleName(role.getRoleName())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Role name already exists");
        }

        return roleRepository.save(role);
    }

    // Get All Roles
    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    // Get Role By ID
    @Override
    public Role getRoleById(Long id) {

        return roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role not found with ID: " + id));
    }

    // Update Role
    @Override
    @Transactional
    public Role updateRole(Long id, Role role) {

        Role existingRole = roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role not found with ID: " + id));

        if (!existingRole.getRoleName().equals(role.getRoleName())
                && roleRepository.existsByRoleNameAndIdNot(
                        role.getRoleName(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Role name already exists");
        }

        existingRole.setRoleName(role.getRoleName());
        existingRole.setDescription(role.getDescription());

        return roleRepository.save(existingRole);
    }

    // Delete Role
    @Override
    @Transactional
    public void deleteRole(Long id) {

        Role existingRole = roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role not found with ID: " + id));

        try {
            roleRepository.delete(existingRole);
            roleRepository.flush();

        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete this role because it is assigned to users");
        }
    }
}
