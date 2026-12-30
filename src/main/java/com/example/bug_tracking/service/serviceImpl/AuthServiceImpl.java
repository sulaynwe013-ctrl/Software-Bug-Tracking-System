package com.example.bug_tracking.service.serviceImpl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;

import javax.crypto.Mac; 
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.bug_tracking.dto.requestDto.ChangePasswordRequestDto;
import com.example.bug_tracking.dto.requestDto.LoginRequestDto;
import com.example.bug_tracking.dto.requestDto.RegisterRequestDto;
import com.example.bug_tracking.dto.requestDto.ResendOtpRequestDto;
import com.example.bug_tracking.dto.requestDto.VerifyOtpRequestDto;
import com.example.bug_tracking.dto.responseDto.AuthResponseDto;
import com.example.bug_tracking.models.EmailVerification;
import com.example.bug_tracking.models.Profile;
import com.example.bug_tracking.models.Role;
import com.example.bug_tracking.models.User;
import com.example.bug_tracking.repository.EmailVerificationRepository;
import com.example.bug_tracking.repository.ProfileRepository;
import com.example.bug_tracking.repository.RoleRepository;
import com.example.bug_tracking.repository.UserRepository;
import com.example.bug_tracking.security.JwtService;
import com.example.bug_tracking.service.AuthService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final EmailVerificationRepository emailVerificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ProfileRepository profileRepository;

    @Value("${otp.pepper}")
    private String otpPepper;

    @Value("${spring.mail.username}")
    private String senderEmail;

    private final SecureRandom secureRandom = new SecureRandom();

    private static final int OTP_EXPIRATION_MINUTES = 5;
    private static final int OTP_RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_OTP_ATTEMPTS = 5;

    // 1. REGISTER
    @Override
    @Transactional
    public String register(RegisterRequestDto request) {

        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Username already exists");
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists");
        }

        Role defaultRole = roleRepository.findByRoleName("USER")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Default USER role not found"));

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(request.getFullName().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Account remains inactive until OTP verification succeeds.
        user.setEnabled(false);
        user.setEmailVerified(false);
        user.setRole(defaultRole);

        userRepository.save(user);

        sendNewOtp(user, null);

        return "Registration successful. Please check your email for the OTP.";
    }

    // 2. VERIFY OTP
    @Override
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public String verifyOtp(VerifyOtpRequestDto request) {

        String email = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid email or OTP"));

        if (user.isEmailVerified()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email is already verified");
        }

        EmailVerification verification = emailVerificationRepository
                .findByUser_Id(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No pending OTP found. Please request a new OTP."));

        if (verification.getVerifiedAt() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email is already verified");
        }

        if (verification.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OTP has expired. Please request a new OTP.");
        }

        if (verification.getAttemptCount() >= MAX_OTP_ATTEMPTS) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Maximum OTP attempts reached. Please request a new OTP.");
        }

        // Count every submitted OTP attempt.
        verification.setAttemptCount(verification.getAttemptCount() + 1);

        String submittedHash = hashOtp(request.getOtp());

        boolean matches = MessageDigest.isEqual(
                verification.getOtpHash().getBytes(StandardCharsets.UTF_8),
                submittedHash.getBytes(StandardCharsets.UTF_8));

        if (!matches) {
            emailVerificationRepository.save(verification);

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Incorrect OTP");
        }

        user.setEmailVerified(true);
        user.setEnabled(true);
        userRepository.save(user);

        // Automatically Create Profile if not exists
        if (!profileRepository.existsByUserId(user.getId())) {

            Profile profile = new Profile();

            profile.setUser(user);
            profile.setBio(null);
            profile.setProfileImage(null);

            profileRepository.save(profile);
        }

        emailVerificationRepository.delete(verification);

        return "Email verified successfully. You can now log in.";
    }

    // 3. RESEND OTP
    @Override
    @Transactional
    public String resendOtp(ResendOtpRequestDto request) {

        String email = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElse(null);

        // Use the same response to avoid revealing registered email addresses.
        if (user == null || user.isEmailVerified()) {
            return "If the account is eligible, a new OTP will be sent.";
        }

        EmailVerification verification = emailVerificationRepository
                .findByUser_Id(user.getId())
                .orElse(null);

        if (verification != null) {
            LocalDateTime nextAllowedTime = verification.getLastSentAt()
                    .plusSeconds(OTP_RESEND_COOLDOWN_SECONDS);

            if (LocalDateTime.now().isBefore(nextAllowedTime)) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Please wait before requesting another OTP.");
            }
        }

        sendNewOtp(user, verification);

        return "If the account is eligible, a new OTP will be sent.";
    }

    // 4. LOGIN
    @Override
    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequestDto request) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsernameOrEmail().trim(),
                            request.getPassword()));

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            User user = userRepository
                    .findByUsernameAndEnabledTrue(userDetails.getUsername())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED, "Invalid login credentials"));

            String token = jwtService.generateToken(userDetails);

            return AuthResponseDto.builder()
                    .accessToken(token)
                    .tokenType("Bearer")
                    .expiresIn(jwtService.getExpirationSeconds())
                    .userId(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .role(user.getRole().getRoleName())
                    .build();

        } catch (org.springframework.security.core.AuthenticationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username/email or password");
        }
    }

    // Generate OTP, hash it, save it, and send email.
    private void sendNewOtp(User user, EmailVerification existingVerification) {

        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));

        LocalDateTime now = LocalDateTime.now();

        EmailVerification verification = existingVerification;

        if (verification == null) {
            verification = new EmailVerification();
            verification.setUser(user);
        }

        verification.setOtpHash(hashOtp(otp));
        verification.setExpiresAt(now.plusMinutes(OTP_EXPIRATION_MINUTES));
        verification.setLastSentAt(now);
        verification.setAttemptCount(0);
        verification.setVerifiedAt(null);

        emailVerificationRepository.save(verification);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(user.getEmail());
        message.setSubject("Software Bug Tracking System - Email Verification");
        message.setText(
                "Hello " + user.getFullName() + ",\n\n"
                        + "Your email verification OTP is: " + otp + "\n\n"
                        + "This OTP will expire in 5 minutes.\n"
                        + "You can request a new OTP after 60 seconds.\n\n"
                        + "If you did not register, please ignore this email.");

        mailSender.send(message);
    }

    // HMAC-SHA256: store only the hash, never the original OTP.
    private String hashOtp(String otp) {

        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    otpPepper.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256");

            mac.init(secretKey);

            byte[] hash = mac.doFinal(
                    otp.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (Exception ex) {
            throw new IllegalStateException("Could not hash OTP", ex);
        }
    }

    @Override
    @Transactional
    public String changePassword(ChangePasswordRequestDto request) {

        // Get currently authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first");
        }

        String username = authentication.getName();

        User user = userRepository.findByUsernameAndEnabledTrue(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        // Check current password
        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect");
        }

        // Check new password confirmation
        if (!request.getNewPassword()
                .equals(request.getConfirmNewPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password and confirmation do not match");
        }

        // Prevent using the same password
        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from current password");
        }

        // Encode and update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);

        return "Password changed successfully";
    }
}