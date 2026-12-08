package com.example.bug_tracking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.Labels;

public interface LabelsRepository extends JpaRepository<Labels, Long> {

       
    // Get all labels
    List<Labels> findAllByOrderByIdAsc();

    // Check duplicate label name
    boolean existsByNameIgnoreCase(String name);

    // Check duplicate name excluding current label
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}

