package com.example.bug_tracking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bug_tracking.dto.requestDto.RoleRequestDto;
import com.example.bug_tracking.dto.responseDto.RoleResponseDto;
import com.example.bug_tracking.models.Role;
import com.example.bug_tracking.service.RoleService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    // Convert Entity to Response DTO
    private RoleResponseDto toResponseDto(Role role) {
        return RoleResponseDto.builder()
                .id(role.getId())
                .roleName(role.getRoleName())
                .description(role.getDescription())
                .build();
    }

    // Create Role
    @PostMapping
    public ResponseEntity<RoleResponseDto> createRole(
            @Valid @RequestBody RoleRequestDto requestDto) {

        Role role = new Role();
        role.setRoleName(requestDto.getRoleName());
        role.setDescription(requestDto.getDescription());

        Role savedRole = roleService.createRole(role);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponseDto(savedRole));
    }

    // Get All Roles
    @GetMapping
    public ResponseEntity<List<RoleResponseDto>> getAllRoles() {

        List<RoleResponseDto> roles = roleService.getAllRoles()
                .stream()
                .map(this::toResponseDto)
                .toList();

        return ResponseEntity.ok(roles);
    }

    // Get Role By ID
    @GetMapping("/{id}")
    public ResponseEntity<RoleResponseDto> getRoleById(
            @PathVariable Long id) {

        Role role = roleService.getRoleById(id);

        return ResponseEntity.ok(toResponseDto(role));
    }

    // Update Role
    @PutMapping("/{id}")
    public ResponseEntity<RoleResponseDto> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody RoleRequestDto requestDto) {

        Role role = new Role();
        role.setRoleName(requestDto.getRoleName());
        role.setDescription(requestDto.getDescription());

        Role updatedRole = roleService.updateRole(id, role);

        return ResponseEntity.ok(toResponseDto(updatedRole));
    }

    // Delete Role
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(
            @PathVariable Long id) {

        roleService.deleteRole(id);

        return ResponseEntity.noContent().build();
    }
}