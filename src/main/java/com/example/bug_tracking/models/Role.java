package com.example.bug_tracking.models;

import java.util.List;

import com.example.bug_tracking.common.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "roles", uniqueConstraints = {
        @UniqueConstraint(name = "uk_roles_role_name", columnNames = "role_name")
})

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Role extends BaseEntity {

    @NotBlank
    @Column(name = "role_name", nullable = false, length = 30)
    private String roleName;

    @Column(name = "description", length = 255)
    private String description;

    @OneToMany(mappedBy = "role")
    private List<User> users;
}