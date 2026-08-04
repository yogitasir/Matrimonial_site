package com.matrimony.site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.matrimony.site.entity.Profile;

@Controller
public class ProfilePageController {

    @GetMapping("/profile-mgmt")
    public String profileForm(@RequestParam(value = "id", required = false) Long id, Model model) {
        model.addAttribute("profile", new Profile());
        model.addAttribute("editId", id);
        return "profile-mgmt";
    }

    @GetMapping("/profiles")
    public String profilesList() {
        return "profiles";
    }

    @GetMapping("/view-profile")
    public String viewProfile() {
        return "view-profile";
    }
}
