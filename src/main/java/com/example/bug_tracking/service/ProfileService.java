package com.example.bug_tracking.service;

import org.springframework.web.multipart.MultipartFile;

import com.example.bug_tracking.dto.requestDto.BioRequestDto;
import com.example.bug_tracking.dto.responseDto.ProfileResponseDto;

public interface ProfileService {

    ProfileResponseDto getMyProfile();

    // Get another user's profile (Read-only)
    ProfileResponseDto getUserProfile(Long userId);

    // Update only Bio
    ProfileResponseDto updateMyBio(BioRequestDto requestDto);

    void deleteMyProfile();

    // Upload or change profile image
    ProfileResponseDto uploadProfileImage(MultipartFile file);

    // Remove profile image
    ProfileResponseDto removeProfileImage();
}