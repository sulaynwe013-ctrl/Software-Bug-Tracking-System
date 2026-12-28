package com.example.bug_tracking.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bug_tracking.dto.responseDto.ProfileResponseDto;
import com.example.bug_tracking.service.ProfileService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/profile/users")
@RequiredArgsConstructor
public class UserProfileController {

    private final ProfileService profileService;

    // Get another user's profile (Read-only)
    @GetMapping("/{userId}")
    public ResponseEntity<ProfileResponseDto> getUserProfile(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                profileService.getUserProfile(userId));
    }
}


