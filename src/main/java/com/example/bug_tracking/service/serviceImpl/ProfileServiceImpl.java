package com.example.bug_tracking.service.serviceImpl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.requestDto.BioRequestDto;
import com.example.bug_tracking.dto.responseDto.ProfileResponseDto;
import com.example.bug_tracking.models.Profile;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.ProfileRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.service.ProfileService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    // Get currently authenticated user
    private User getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getPrincipal().equals("anonymousUser")) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first");
        }

        String username = authentication.getName();

        return userRepository.findByUsernameAndEnabledTrue(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));
    }

    // Get current user's profile
    private Profile getCurrentProfile() {

        User user = getCurrentUser();

        return profileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Profile not found. Please create your profile first."));
    }

    // Convert Entity to Response DTO
    private ProfileResponseDto mapToResponse(Profile profile) {

        User user = profile.getUser();

        return ProfileResponseDto.builder()
                .id(profile.getId())
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .profileImage(profile.getProfileImage())
                .bio(profile.getBio())
                .build();
    }

    // Get My Profile
    @Override
    @Transactional(readOnly = true)
    public ProfileResponseDto getMyProfile() {

        return mapToResponse(getCurrentProfile());
    }

    // Get another user's profile (Read-only)
    @Override
    @Transactional(readOnly = true)
    public ProfileResponseDto getUserProfile(Long userId) {

        // Find enabled user
        User user = userRepository.findByIdAndEnabledTrue(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        // Get profile if it exists
        return profileRepository.findByUserId(userId)
                .map(this::mapToResponse)
                .orElseGet(() -> ProfileResponseDto.builder()
                        .userId(user.getId())
                        .username(user.getUsername())
                        .fullName(user.getFullName())
                        .email(user.getEmail())
                        .profileImage(null)
                        .bio(null)
                        .build());
    }

    // Update My Bio
    @Override
    public ProfileResponseDto updateMyBio(BioRequestDto requestDto) {

        Profile profile = getCurrentProfile();

        profile.setBio(requestDto.getBio());

        Profile updatedProfile = profileRepository.save(profile);

        return mapToResponse(updatedProfile);
    }

    // Delete My Profile
    @Override
    public void deleteMyProfile() {

        Profile profile = getCurrentProfile();

        deleteOldImage(profile.getProfileImage());

        profileRepository.delete(profile);
    }

    // Upload or Change Profile Image
    @Override
    public ProfileResponseDto uploadProfileImage(MultipartFile file) {

        Profile profile = getCurrentProfile();

        validateImage(file);

        String contentType = file.getContentType();

        String extension;

        if ("image/jpeg".equalsIgnoreCase(contentType)) {
            extension = ".jpg";
        } else if ("image/png".equalsIgnoreCase(contentType)) {
            extension = ".png";
        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only JPG, JPEG and PNG images are allowed");
        }

        String fileName = UUID.randomUUID() + extension;

        Path uploadPath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path targetPath = uploadPath.resolve(fileName).normalize();

        if (!targetPath.startsWith(uploadPath)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid file path");
        }

        try {
            Files.createDirectories(uploadPath);

            file.transferTo(targetPath);

            String oldImage = profile.getProfileImage();

            profile.setProfileImage(
                    "/uploads/profiles/" + fileName);

            Profile savedProfile = profileRepository.save(profile);

            // Delete old image after new image is saved
            deleteOldImage(oldImage);

            return mapToResponse(savedProfile);

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to upload profile image");
        }
    }

    // Validate Image
    private void validateImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select an image");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Image size must not exceed 5MB");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equalsIgnoreCase("image/jpeg") ||
                        contentType.equalsIgnoreCase("image/png"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only JPG, JPEG and PNG images are allowed");
        }

        try (InputStream inputStream = file.getInputStream()) {

            BufferedImage image = ImageIO.read(inputStream);

            if (image == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid image file");
            }

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read image file");
        }
    }

    // Delete previously uploaded image safely
    private void deleteOldImage(String imageUrl) {

        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }

        String prefix = "/uploads/profiles/";

        if (!imageUrl.startsWith(prefix)) {
            return;
        }

        String fileName = imageUrl.substring(prefix.length());

        if (fileName.contains("/") || fileName.contains("\\")) {
            return;
        }

        try {
            Path uploadPath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Path imagePath = uploadPath.resolve(fileName).normalize();

            if (imagePath.startsWith(uploadPath)) {
                Files.deleteIfExists(imagePath);
            }

        } catch (IOException e) {
            // Keep the database operation successful.
        }
    }

    // Remove Profile Image
    @Override
    public ProfileResponseDto removeProfileImage() {

        Profile profile = getCurrentProfile();

        String oldImage = profile.getProfileImage();

        profile.setProfileImage(null);

        Profile savedProfile = profileRepository.save(profile);

        deleteOldImage(oldImage);

        return mapToResponse(savedProfile);
    }
}