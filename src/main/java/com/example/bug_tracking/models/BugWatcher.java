package com.example.bug_tracking.models;

import com.example.bug_tracking.common.BaseEntity;

import jakarta.persistence.Entity;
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
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Table (name = "bug_watchers",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_bug_watcher", columnNames = { "bug_id", "user_id" })
    }
)  
public class BugWatcher extends BaseEntity {

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "bug_id", nullable = false)
    private Bug bug;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "user_id", nullable = false)            
    private User user;

}
