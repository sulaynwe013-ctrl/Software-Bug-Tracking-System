
package com.example.bug_tracking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bug_tracking.models.Profile;

public interface ProfileRepository extends JpaRepository<Profile, Long> {

    // Find profile by user ID
    Optional<Profile> findByUserId(Long userId);

    // Check whether a user already has a profile
    boolean existsByUserId(Long userId);
}
