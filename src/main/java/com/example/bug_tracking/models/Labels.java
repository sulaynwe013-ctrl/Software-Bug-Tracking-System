
package com.example.bug_tracking.models;

import java.util.HashSet;
import java.util.Set;

import com.example.bug_tracking.common.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "labels", uniqueConstraints = {
        @UniqueConstraint(name = "uk_label_name", columnNames = { "name" })
})
@NoArgsConstructor
@AllArgsConstructor
public class Labels extends BaseEntity {

    @NotBlank
    @Size(max = 50)
    @Column(name = "name", nullable = false, length = 50, unique = true)
    private String name;

    // to create join table with Label entity
    @ManyToMany(mappedBy = "labels", fetch = FetchType.LAZY)
    private Set<Bug> bugs = new HashSet<>();

}
