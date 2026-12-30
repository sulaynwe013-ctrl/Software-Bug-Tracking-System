package com.example.bug_tracking.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.bug_tracking.dto.requestDto.ChangePasswordRequestDto;
import com.example.bug_tracking.dto.requestDto.LoginRequestDto;
import com.example.bug_tracking.dto.requestDto.RegisterRequestDto;
import com.example.bug_tracking.dto.requestDto.ResendOtpRequestDto;
import com.example.bug_tracking.dto.requestDto.VerifyOtpRequestDto;
import com.example.bug_tracking.dto.responseDto.AuthResponseDto;
import com.example.bug_tracking.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @Valid @RequestBody RegisterRequestDto request) {

        String message = authService.register(request);

        return ResponseEntity.ok(Map.of("message", message));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, String>> verifyOtp(
            @Valid @RequestBody VerifyOtpRequestDto request) {

        String message = authService.verifyOtp(request);

        return ResponseEntity.ok(Map.of("message", message));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<Map<String, String>> resendOtp(
            @Valid @RequestBody ResendOtpRequestDto request) {

        String message = authService.resendOtp(request);

        return ResponseEntity.ok(Map.of("message", message));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(
            @Valid @RequestBody LoginRequestDto request) {

        AuthResponseDto response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordRequestDto request) {

        String message = authService.changePassword(request);

        return ResponseEntity.ok(Map.of("message", message));
    }
}