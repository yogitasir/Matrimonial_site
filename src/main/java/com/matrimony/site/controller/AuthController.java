package com.matrimony.site.controller;

import com.matrimony.site.dto.AuthResponse;
import com.matrimony.site.dto.LoginRequest;
import com.matrimony.site.dto.RegisterRequest;
import com.matrimony.site.dto.ResendEmailOtpRequest;
import com.matrimony.site.dto.VerifyEmailRequest;
import com.matrimony.site.entity.Role;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import com.matrimony.site.serviceImpl.EmailVerificationService;
import com.matrimony.site.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private EmailVerificationService emailVerificationService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (!emailVerificationService.isMailConfigured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                    "message", "Email verification is not configured. Contact administrator."
            ));
        }

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email already registered"));
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setProfileFor(request.getProfileFor());
        user.setRole(Role.USER);
        user.setEmailVerified(false);

        userRepository.save(user);

        try {
            emailVerificationService.sendVerificationOtp(user);
        } catch (IllegalStateException ex) {
            userRepository.delete(user);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", ex.getMessage()));
        } catch (Exception ex) {
            userRepository.delete(user);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "message", "Could not send verification OTP. Please check email settings and try again."
            ));
        }

        return ResponseEntity.ok(Map.of(
                "message", "Registration successful. Enter the 6-digit OTP sent to your email.",
                "email", email,
                "needsVerification", true
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        String email = normalizeEmail(request.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword())
            );
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password"));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Authentication failed"));
        }

        User user = userRepository.findByEmail(email).orElseThrow();

        if (emailVerificationService.isVerificationRequired(user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "message", "Please verify your email with the OTP sent to your inbox before logging in.",
                    "needsVerification", true,
                    "email", user.getEmail()
            ));
        }

        return ResponseEntity.ok(buildAuthResponse(user));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestBody VerifyEmailRequest request) {
        if (request.getEmail() == null || request.getOtp() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email and OTP are required"));
        }

        try {
            User user = emailVerificationService.verifyEmail(request.getEmail(), request.getOtp());
            return ResponseEntity.ok(buildAuthResponse(user));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PostMapping("/resend-email-otp")
    public ResponseEntity<?> resendEmailOtp(@RequestBody ResendEmailOtpRequest request) {
        try {
            emailVerificationService.resendVerificationOtp(request.getEmail());
            return ResponseEntity.ok(Map.of(
                    "message", "A new OTP has been sent to your registered email address."
            ));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", ex.getMessage()));
        }
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponse(
                token,
                user.getEmail(),
                user.getFirstName(),
                user.getRole().name(),
                Boolean.TRUE.equals(user.getEmailVerified())
        );
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
