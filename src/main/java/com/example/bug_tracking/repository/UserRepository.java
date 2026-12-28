package com.example.bug_tracking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.bug_tracking.models.User;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findByEnabledTrue();

    Optional<User> findByIdAndEnabledTrue(Long id);

    // find By username
    Optional<User> findByUsername(String username);

    Optional<User> findByUsernameAndEnabledTrue(String username);

    // find by email
    Optional<User> findByEmail(String email);

    Optional<User> findByEmailAndEnabledTrue(String email);

    // check this username exists or not
    boolean existsByUsername(String username);

    // check this email exists or not
    boolean existsByEmail(String email);

    @Query("""
                SELECT u FROM User u
                WHERE u.enabled = true
                AND (
                    LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            """)
    List<User> searchEnabledUsers(@Param("keyword") String keyword);
}
