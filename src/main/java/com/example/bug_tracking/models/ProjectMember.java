package com.example.bug_tracking.models;

import java.time.LocalDateTime;

import com.example.bug_tracking.common.BaseEntity;
import com.example.bug_tracking.enums.ProjectRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "project_member", uniqueConstraints = {
        @UniqueConstraint(name = "uk_project_member", columnNames = { "project_id", "user_id" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class ProjectMember extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "project_role", nullable = false, length = 30)
    private ProjectRole projectRole;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "removed_at")
    private LocalDateTime removedAt;
    
}
