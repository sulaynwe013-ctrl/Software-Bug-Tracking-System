
package com.example.bug_tracking.service;

import java.util.List;
import java.util.Optional;

import com.example.bug_tracking.models.User;

public interface UserService {

    // Create
    User createUser(User user);

    // Read
    List<User> getAllUsers();

    Optional<User> getUserById(Long id);

    Optional<User> getUserByUsername(String username);

    Optional<User> getUserByEmail(String email);

    // Search
    List<User> searchEnabledUsers(String keyword);

    // Update
    User updateUser(Long id, User user);

    // Delete / Disable
    void disableUser(Long id);

    // Check
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}