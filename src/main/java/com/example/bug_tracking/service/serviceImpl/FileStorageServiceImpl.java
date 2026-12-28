package com.example.bug_tracking.service.serviceImpl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.example.bug_tracking.service.FileStorageService;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path rootLocation = Paths.get("uploads", "bug-attachments").toAbsolutePath().normalize();

    public FileStorageServiceImpl() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory.", e);
        }
    }

    @Override
    public String storeFile(MultipartFile file, Long bugId) {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Cannot upload an empty file.");
        }

        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());

        if (originalFileName.isBlank()
                || originalFileName.contains("..")
                || originalFileName.contains("/")
                || originalFileName.contains("\\")) {
            throw new RuntimeException("Invalid file name.");
        }

        String storedFileName = UUID.randomUUID() + "_" + originalFileName;

        Path bugDirectory = rootLocation.resolve("bug-" + bugId).normalize();

        if (!bugDirectory.startsWith(rootLocation)) {
            throw new RuntimeException("Invalid upload path.");
        }

        try {
            Files.createDirectories(bugDirectory);

            Path targetLocation = bugDirectory.resolve(storedFileName).normalize();

            if (!targetLocation.startsWith(bugDirectory)) {
                throw new RuntimeException("Invalid file path.");
            }

            Files.copy(
                    file.getInputStream(),
                    targetLocation,
                    StandardCopyOption.REPLACE_EXISTING);

            return rootLocation.relativize(targetLocation).toString()
                    .replace("\\", "/");

        } catch (IOException e) {
            throw new RuntimeException("Could not store file.", e);
        }
    }

    @Override
    public byte[] loadFile(String filePath) {

        try {
            Path targetLocation = rootLocation.resolve(filePath).normalize();

            if (!targetLocation.startsWith(rootLocation)) {
                throw new RuntimeException("Invalid file path.");
            }

            return Files.readAllBytes(targetLocation);

        } catch (IOException e) {
            throw new RuntimeException("Could not load file.", e);
        }
    }

    @Override
    public void deleteFile(String filePath) {

        try {
            Path targetLocation = rootLocation.resolve(filePath).normalize();

            if (!targetLocation.startsWith(rootLocation)) {
                throw new RuntimeException("Invalid file path.");
            }

            Files.deleteIfExists(targetLocation);

        } catch (IOException e) {
            throw new RuntimeException("Could not delete file.", e);
        }
    }
}