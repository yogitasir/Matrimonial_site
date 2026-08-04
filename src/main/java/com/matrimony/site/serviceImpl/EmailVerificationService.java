package com.matrimony.site.serviceImpl;

import com.matrimony.site.entity.Role;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
@Transactional
public class EmailVerificationService {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${app.verification.otp-expiry-minutes:10}")
    private int otpExpiryMinutes;

    @Value("${app.verification.resend-cooldown-seconds:60}")
    private int resendCooldownSeconds;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailNotificationService emailNotificationService;

    public void sendVerificationOtp(User user) {
        ensureMailConfigured();

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            return;
        }

        if (user.getEmailOtpSentAt() != null
                && user.getEmailOtpSentAt().plusSeconds(resendCooldownSeconds).isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Please wait before requesting a new OTP");
        }

        String otp = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(otpExpiryMinutes);

        user.setEmailOtpHash(passwordEncoder.encode(otp));
        user.setEmailOtpExpiresAt(expiresAt);
        user.setEmailOtpSentAt(LocalDateTime.now());
        userRepository.save(user);

        emailNotificationService.sendVerificationOtp(user, otp);
    }

    public User verifyEmail(String email, String otp) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            return user;
        }

        validateOtp(user, otp);
        return markVerified(user);
    }

    public void resendVerificationOtp(String email) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new IllegalArgumentException("No account found for this email"));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new IllegalArgumentException("Email is already verified");
        }

        sendVerificationOtp(user);
    }

    public boolean isVerificationRequired(User user) {
        if (user.getRole() == Role.ADMIN) {
            return false;
        }
        return !Boolean.TRUE.equals(user.getEmailVerified());
    }

    public boolean isMailConfigured() {
        return mailEnabled && mailUsername != null && !mailUsername.isBlank();
    }

    private User markVerified(User user) {
        user.setEmailVerified(true);
        user.setEmailVerifiedAt(LocalDateTime.now());
        user.setEmailOtpHash(null);
        user.setEmailOtpExpiresAt(null);
        user.setEmailOtpSentAt(null);
        return userRepository.save(user);
    }

    private void validateOtp(User user, String otp) {
        if (otp == null || otp.isBlank()) {
            throw new IllegalArgumentException("OTP is required");
        }

        String normalizedOtp = otp.trim();
        if (!normalizedOtp.matches("\\d{6}")) {
            throw new IllegalArgumentException("OTP must be a 6-digit number");
        }

        if (user.getEmailOtpHash() == null || user.getEmailOtpExpiresAt() == null) {
            throw new IllegalArgumentException("No OTP found for this email. Please request a new one.");
        }

        if (user.getEmailOtpExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("OTP has expired. Please request a new one.");
        }

        if (!passwordEncoder.matches(normalizedOtp, user.getEmailOtpHash())) {
            throw new IllegalArgumentException("Invalid OTP. Check the code sent to your email.");
        }
    }

    private void ensureMailConfigured() {
        if (!isMailConfigured()) {
            throw new IllegalStateException(
                    "Email service is not configured. Set app.mail.enabled=true and Gmail SMTP in application-local.properties, then restart.");
        }
    }

    private String generateOtp() {
        int value = RANDOM.nextInt(1_000_000);
        return String.format(Locale.US, "%06d", value);
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
