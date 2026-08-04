package com.matrimony.site.controller;

import com.matrimony.site.dto.NotificationSummaryResponse;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import com.matrimony.site.serviceImpl.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/summary")
    public NotificationSummaryResponse summary(Authentication authentication) {
        return notificationService.getSummary(getCurrentUser(authentication).getId());
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
