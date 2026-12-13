package com.example.bug_tracking.models;

import java.util.HashSet;
import java.util.Set;

import com.example.bug_tracking.common.BaseEntity;
import com.example.bug_tracking.enums.BugPriority;
import com.example.bug_tracking.enums.BugSeverity;
import com.example.bug_tracking.enums.BugStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Table(name = "bugs", uniqueConstraints = {
                @UniqueConstraint(name = "uk_bug_project_issue", columnNames = {
                                "project_id", "issue_number"
                })
})

public class Bug extends BaseEntity {

        @NotNull
        @Column(name = "issue_number", nullable = false)
        private Integer issueNumber;

        @NotBlank
        @Size(max = 200)
        @Column(name = "title", nullable = false, length = 200)
        private String title;

        @Column(name = "description", columnDefinition = "TEXT")
        private String description;

        @Column(name = "steps_to_reproduce", columnDefinition = "TEXT")
        private String stepsToReproduce;

        @Column(name = "expected_result", columnDefinition = "TEXT")
        private String expectedResult;

        @Column(name = "actual_result", columnDefinition = "TEXT")
        private String actualResult;

        @NotNull
        @Enumerated(EnumType.STRING)
        @Column(name = "status", nullable = false, length = 30)
        private BugStatus status = BugStatus.OPEN;

        @NotNull
        @Enumerated(EnumType.STRING)
        @Column(name = "priority", nullable = false, length = 30)
        private BugPriority priority = BugPriority.MEDIUM;

        @NotNull
        @Enumerated(EnumType.STRING)
        @Column(name = "severity", nullable = false, length = 30)
        private BugSeverity severity = BugSeverity.MINOR;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "project_id", nullable = false)
        private Project project;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "reporter_id", nullable = false)
        private User reporter;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "assigned_id")
        private User assignee;

        @Column(name = "active", nullable = false)
        private boolean active = true;

        // To create join table with Labels Entity
        @ManyToMany(fetch = FetchType.LAZY)
        @JoinTable(name = "bug_labels", joinColumns = @JoinColumn(name = "bug_id"), inverseJoinColumns = @JoinColumn(name = "label_id"))
        private Set<Labels> labels = new HashSet<>();

}
