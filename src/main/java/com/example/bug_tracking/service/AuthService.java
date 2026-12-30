package com.example.bug_tracking.service;

import com.example.bug_tracking.dto.requestDto.RegisterRequestDto;
import com.example.bug_tracking.dto.requestDto.VerifyOtpRequestDto;
import com.example.bug_tracking.dto.requestDto.ResendOtpRequestDto;
import com.example.bug_tracking.dto.requestDto.ChangePasswordRequestDto;
import com.example.bug_tracking.dto.requestDto.LoginRequestDto;
import com.example.bug_tracking.dto.responseDto.AuthResponseDto;

public interface AuthService {

    String register(RegisterRequestDto request);

    String verifyOtp(VerifyOtpRequestDto request);

    String resendOtp(ResendOtpRequestDto request);

    AuthResponseDto login(LoginRequestDto request);

    String changePassword(ChangePasswordRequestDto request);
}