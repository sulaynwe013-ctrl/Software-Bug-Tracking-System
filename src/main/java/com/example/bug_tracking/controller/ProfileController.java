
package com.example.bug_tracking.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.bug_tracking.dto.requestDto.BioRequestDto;
import com.example.bug_tracking.dto.requestDto.ProfileRequestDto;
import com.example.bug_tracking.dto.responseDto.ProfileResponseDto;
import com.example.bug_tracking.service.ProfileService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // Create Profile
    @PostMapping
    public ResponseEntity<ProfileResponseDto> createProfile(
            @Valid @RequestBody ProfileRequestDto requestDto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(profileService.createProfile(requestDto));
    }

    // Get My Profile
    @GetMapping("/me")
    public ResponseEntity<ProfileResponseDto> getMyProfile() {

        return ResponseEntity.ok(profileService.getMyProfile());
    }

    // Update My Bio
    @PatchMapping("/me/bio")
    public ResponseEntity<ProfileResponseDto> updateMyBio(
            @Valid @RequestBody BioRequestDto requestDto) {

        return ResponseEntity.ok(
                profileService.updateMyBio(requestDto));
    }

    // Delete My Profile
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMyProfile() {

        profileService.deleteMyProfile();

        return ResponseEntity.noContent().build();
    }

    // Upload or Change Profile Image
    @PostMapping("/me/image")
    public ResponseEntity<ProfileResponseDto> uploadProfileImage(
            @RequestPart("file") MultipartFile file) {

        return ResponseEntity.ok(
                profileService.uploadProfileImage(file));
    }

    // Remove Profile Image
    @DeleteMapping("/me/image")
    public ResponseEntity<ProfileResponseDto> removeProfileImage() {

        return ResponseEntity.ok(
                profileService.removeProfileImage());
    }
}
