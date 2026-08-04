package com.matrimony.site.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class MailStatusController {

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @GetMapping("/mail-status")
    public Map<String, Object> mailStatus() {
        boolean configured = mailUsername != null && !mailUsername.isBlank();
        return Map.of(
                "mailEnabled", mailEnabled,
                "smtpConfigured", configured,
                "fromEmail", configured ? mailUsername : "",
                "readyToSend", mailEnabled && configured,
                "hint", mailEnabled && configured
                        ? "Real verification emails will be sent to users."
                        : "Edit application-local.properties in the project root, add Gmail App Password, set app.mail.enabled=true, then restart."
        );
    }
}
