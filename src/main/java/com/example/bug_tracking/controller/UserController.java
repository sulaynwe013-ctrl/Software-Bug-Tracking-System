package com.example.bug_tracking.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.requestDto.UserRequestDto;
import com.example.bug_tracking.dto.requestDto.UserUpdateRequestDto;
import com.example.bug_tracking.dto.responseDto.UserResponseDto;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

        private final UserService userService;

        // Convert User Entity to UserResponseDto
        private UserResponseDto toResponseDto(User user) {

                return UserResponseDto.builder()
                                .id(user.getId())
                                .username(user.getUsername())
                                .email(user.getEmail())
                                .fullName(user.getFullName())
                                .enabled(user.isEnabled())
                                .build();
        }

        // Create User
        @PostMapping
        public ResponseEntity<UserResponseDto> createUser(
                        @Valid @RequestBody UserRequestDto requestDto) {

                User user = new User();

                user.setUsername(requestDto.getUsername());
                user.setEmail(requestDto.getEmail());
                user.setPassword(requestDto.getPassword());
                user.setFullName(requestDto.getFullName());

                User savedUser = userService.createUser(user);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(toResponseDto(savedUser));
        }

        // Get All Users
        @GetMapping
        public ResponseEntity<List<UserResponseDto>> getAllUsers() {

                List<UserResponseDto> users = userService.getAllUsers()
                                .stream()
                                .map(this::toResponseDto)
                                .toList();

                return ResponseEntity.ok(users);
        }

        // Get User By ID
        @GetMapping("/{id}")
        public ResponseEntity<UserResponseDto> getUserById(
                        @PathVariable Long id) {

                User user = userService.getUserById(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "User not found"));

                return ResponseEntity.ok(toResponseDto(user));
        }

        // Get User By Username
        @GetMapping("/username/{username}")
        public ResponseEntity<UserResponseDto> getUserByUsername(
                        @PathVariable String username) {

                User user = userService.getUserByUsername(username)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "User not found"));

                return ResponseEntity.ok(toResponseDto(user));
        }

        // Get User By Email
        @GetMapping("/email/{email}")
        public ResponseEntity<UserResponseDto> getUserByEmail(
                        @PathVariable String email) {

                User user = userService.getUserByEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "User not found"));

                return ResponseEntity.ok(toResponseDto(user));
        }

        // Search Users by Username or Email
        @GetMapping("/search")
        public ResponseEntity<List<UserResponseDto>> searchUsers(
                        @RequestParam String keyword) {

                List<UserResponseDto> users = userService.searchEnabledUsers(keyword)
                                .stream()
                                .map(this::toResponseDto)
                                .toList();

                return ResponseEntity.ok(users);
        }

        // Update User
        @PutMapping("/{id}")
        public ResponseEntity<UserResponseDto> updateUser(
                        @PathVariable Long id,
                        @Valid @RequestBody UserUpdateRequestDto requestDto) {

                User user = new User();

                user.setUsername(requestDto.getUsername());
                user.setEmail(requestDto.getEmail());
                user.setFullName(requestDto.getFullName());

                User updatedUser = userService.updateUser(id, user);

                return ResponseEntity.ok(toResponseDto(updatedUser));
        }

        // Disable User
        @PatchMapping("/{id}/disable")
        public ResponseEntity<Void> disableUser(
                        @PathVariable Long id) {

                userService.disableUser(id);

                return ResponseEntity.noContent().build();
        }

        // Error Cause Message

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<Map<String, Object>> handleResponseStatusException(
                        ResponseStatusException ex) {

                Map<String, Object> error = new HashMap<>();

                error.put("status", ex.getStatusCode().value());
                error.put("error", ex.getStatusCode().toString());
                error.put("message", ex.getReason());

                return ResponseEntity
                                .status(ex.getStatusCode())
                                .body(error);
        }
}
