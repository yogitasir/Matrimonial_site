package com.matrimony.site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    /**
     * Serves the dashboard HTML shell. This route stays public because browser
     * navigation cannot attach the JWT Authorization header. User data is loaded
     * client-side via /api/user/me using the token from localStorage.
     */
    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }
}
