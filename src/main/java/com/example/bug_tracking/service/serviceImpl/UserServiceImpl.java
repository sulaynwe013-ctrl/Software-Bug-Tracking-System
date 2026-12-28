
package com.example.bug_tracking.service.serviceImpl;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.models.Profile;
import com.example.bug_tracking.models.Role;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.ProfileRepository;
import com.example.bug_tracking.repository.RoleRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProfileRepository profileRepository;

    // Create User with Default Profile
    @Override
    @Transactional
    public User createUser(User user) {

        // Check duplicate username
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists");
        }

        // Check duplicate email
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        // Get default USER role
        Role defaultRole = roleRepository.findByRoleName("USER")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Default USER role not found"));

        // Assign default role
        user.setRole(defaultRole);

        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 1. Save User
        User savedUser = userRepository.save(user);

        // 2. Automatically Create Profile
        Profile profile = new Profile();

        profile.setUser(savedUser);
        profile.setBio(null);
        profile.setProfileImage(null);

        profileRepository.save(profile);

        // 3. Return saved User
        return savedUser;
    }

    // Get All Users
    @Override
    public List<User> getAllUsers() {
        return userRepository.findByEnabledTrue();
    }

    // Get User By ID
    @Override
    public Optional<User> getUserById(Long id) {
        return userRepository.findByIdAndEnabledTrue(id);
    }

    // Get User By Username
    @Override
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsernameAndEnabledTrue(username);
    }

    // Get User By Email
    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmailAndEnabledTrue(email);
    }

    // Update
    @Override
    @Transactional
    public User updateUser(Long id, User user) {

        User existingUser = userRepository.findByIdAndEnabledTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with ID: " + id));

        existingUser.setUsername(user.getUsername());
        existingUser.setEmail(user.getEmail());
        existingUser.setFullName(user.getFullName());

        return userRepository.save(existingUser);
    }

    // Disable User
    @Override
    @Transactional
    public void disableUser(Long id) {

        User existingUser = userRepository.findByIdAndEnabledTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with ID: " + id));

        existingUser.setEnabled(false);

        userRepository.save(existingUser);
    }

    // Check Username
    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    // Check Email
    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    // Search Users by Username or Email
    @Override
    public List<User> searchEnabledUsers(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        return userRepository.searchEnabledUsers(keyword.trim());
    }

}