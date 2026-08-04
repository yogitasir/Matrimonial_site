package com.matrimony.site.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class MailStartupConfig implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(MailStartupConfig.class);

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Override
    public void run(String... args) {
        if (!mailEnabled) {
            log.warn("""
                    
                    ======================================================
                    EMAIL IS DISABLED — verification links are NOT sent.
                    To receive real emails on your Gmail inbox:
                      1. Open: application-local.properties (project root)
                      2. Set spring.mail.username=your@gmail.com
                      3. Set spring.mail.password=your Gmail App Password
                      4. Set app.mail.enabled=true
                      5. Restart this application
                    ======================================================
                    """);
            return;
        }

        if (mailUsername == null || mailUsername.isBlank()) {
            log.error("""
                    
                    ======================================================
                    app.mail.enabled=true but spring.mail.username is empty!
                    Add your Gmail address in application-local.properties
                    ======================================================
                    """);
            return;
        }

        log.info("Email sending ENABLED — verification links will be sent from {}", mailUsername);
    }
}
