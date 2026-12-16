
package com.example.bug_tracking.service;

import org.springframework.web.multipart.MultipartFile;

import com.example.bug_tracking.dto.requestDto.ProfileRequestDto;
import com.example.bug_tracking.dto.requestDto.BioRequestDto;
import com.example.bug_tracking.dto.responseDto.ProfileResponseDto;

public interface ProfileService {

    ProfileResponseDto getMyProfile();

    // Update only Bio
    ProfileResponseDto updateMyBio(BioRequestDto requestDto);

    void deleteMyProfile();

    // Upload or change profile image
    ProfileResponseDto uploadProfileImage(MultipartFile file);

    // Remove profile image
    ProfileResponseDto removeProfileImage();
}
