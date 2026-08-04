package com.matrimony.site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String showIndexPage() {
        return "index";

    }
    @GetMapping("/login")
    public String login() {
        return "login";
    }

//    @GetMapping("/find-matches")
//    public String getAllProfile() {
//        return "profile";
//    }
//    @GetMapping("/dashboard")
//    public String dashboard() {
//        return "dashboard";
//    }
//    @GetMapping("/profile-mgmt")
//    public String profileMgmt() {
//        return "profile-mgmt";
//    }
    @GetMapping("/success")
    public String successStory() {
       return "success_story";
    }

    @GetMapping("/find-matches")
    public String findMatches() {
        return "find-matches";
    }

    @GetMapping("/messages")
    public String messages() {
        return "messages";
    }

    @GetMapping("/verify-email")
    public String verifyEmail() {
        return "verify-email";
    }

}
