package com.matrimony.site.config;

import com.matrimony.site.entity.Role;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class EmailVerificationBackfill implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(EmailVerificationBackfill.class);

    private final UserRepository userRepository;

    public EmailVerificationBackfill(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        int updated = 0;
        for (User user : userRepository.findByEmailVerifiedIsNullOrEmailVerifiedFalse()) {
            if (shouldAutoVerify(user)) {
                user.setEmailVerified(true);
                user.setEmailVerifiedAt(LocalDateTime.now());
                user.setEmailOtpHash(null);
                user.setEmailOtpExpiresAt(null);
                user.setEmailOtpSentAt(null);
                userRepository.save(user);
                updated++;
            }
        }
        if (updated > 0) {
            log.info("Auto-verified {} existing admin/demo account(s)", updated);
        }
    }

    private boolean shouldAutoVerify(User user) {
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        String email = user.getEmail();
        return email != null && email.endsWith("@matrimony.demo");
    }
}
