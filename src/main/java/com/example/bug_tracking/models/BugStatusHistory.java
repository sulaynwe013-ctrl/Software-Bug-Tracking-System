package com.example.bug_tracking.models;

import com.example.bug_tracking.common.BaseEntity;
import com.example.bug_tracking.enums.BugStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Table(name="bug_status_history")

public class BugStatusHistory extends BaseEntity {

    @Enumerated (EnumType.STRING)
    @Column (name = "old_status",length=30)
    private BugStatus oldStatus;

    @NotNull
    @Enumerated (EnumType.STRING)
    @Column (name = "new_status",length=30)
    private BugStatus newStatus;

    @Column (name = "note", columnDefinition = "TEXT")
    private String note;

    @ManyToOne (fetch= FetchType.LAZY)
    @JoinColumn (name = "bug_id", nullable = false)
    private Bug bug;

    @ManyToOne (fetch= FetchType.LAZY)
    @JoinColumn (name = "changed_by", nullable = false)
    private User changedBy;

    

}
