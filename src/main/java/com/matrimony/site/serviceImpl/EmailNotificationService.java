package com.matrimony.site.serviceImpl;

import com.matrimony.site.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${app.mail.from-name:Eternal Ties}")
    private String fromName;

    @Value("${app.base-url:http://localhost:8081}")
    private String baseUrl;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Async
    public void notifyConnectionRequest(User sender, User receiver) {
        String subject = sender.getFirstName() + " sent you a connection request";
        String body = """
                Hello %s,

                %s %s would like to connect with you on Eternal Ties.

                Log in to your dashboard to accept or reject this request:
                http://localhost:8081/dashboard

                — Eternal Ties Team
                """.formatted(
                receiver.getFirstName(),
                sender.getFirstName(),
                sender.getLastName()
        );
        send(receiver.getEmail(), subject, body);
    }

    @Async
    public void notifyRequestAccepted(User sender, User receiver) {
        String subject = receiver.getFirstName() + " accepted your connection request";
        String body = """
                Hello %s,

                Great news! %s %s accepted your connection request.

                You can now start chatting (up to the free message limit):
                http://localhost:8081/messages

                — Eternal Ties Team
                """.formatted(
                sender.getFirstName(),
                receiver.getFirstName(),
                receiver.getLastName()
        );
        send(sender.getEmail(), subject, body);
    }

    @Async
    public void notifyRequestRejected(User sender, User receiver) {
        String subject = "Update on your connection request";
        String body = """
                Hello %s,

                %s %s was unable to accept your connection request at this time.

                You may send a new request later from Find Matches:
                http://localhost:8081/find-matches

                — Eternal Ties Team
                """.formatted(
                sender.getFirstName(),
                receiver.getFirstName(),
                receiver.getLastName()
        );
        send(sender.getEmail(), subject, body);
    }

    public void sendVerificationOtp(User user, String otp) {
        String verifyPageLink = baseUrl + "/verify-email?email="
                + java.net.URLEncoder.encode(user.getEmail(), java.nio.charset.StandardCharsets.UTF_8);
        String subject = "Your Eternal Ties verification code";
        String body = """
                Hello %s,

                Your email verification code is:

                %s

                Enter this code on the verification page to activate your account:
                %s

                This code expires in 10 minutes and can only be used for this email address.

                If you did not create an account, ignore this email.

                — Eternal Ties Team
                """.formatted(user.getFirstName(), otp, verifyPageLink);
        sendOrThrow(user.getEmail(), subject, body);
        log.info("Verification OTP sent to {}", user.getEmail());
    }

    @Async
    public void notifyNewChatMessage(User recipient, User sender, String preview) {
        String subject = "New message from " + sender.getFirstName();
        String body = """
                Hello %s,

                You received a new message from %s %s:
                "%s"

                Open your inbox:
                http://localhost:8081/messages

                — Eternal Ties Team
                """.formatted(
                recipient.getFirstName(),
                sender.getFirstName(),
                sender.getLastName(),
                preview
        );
        send(recipient.getEmail(), subject, body);
    }

    private void send(String to, String subject, String body) {
        if (!mailEnabled || mailSender == null || fromEmail == null || fromEmail.isBlank()) {
            log.info("[Email notification -> {}] Subject: {} | Body: {}", to, subject, body.replace("\n", " "));
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromName + " <" + fromEmail + ">");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (Exception ex) {
            log.warn("Failed to send email to {}: {}", to, ex.getMessage());
        }
    }

    private void sendOrThrow(String to, String subject, String body) {
        if (!mailEnabled) {
            send(to, subject, body);
            return;
        }
        if (mailSender == null || fromEmail == null || fromEmail.isBlank()) {
            throw new IllegalStateException(
                    "Email is enabled but SMTP is not configured. Set spring.mail.username and spring.mail.password in application-local.properties");
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromName + " <" + fromEmail + ">");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to send verification email: " + ex.getMessage(), ex);
        }
    }
}
