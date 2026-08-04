package com.matrimony.site.controller;

import com.matrimony.site.dto.UserResponse;
import com.matrimony.site.entity.Profile;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.ProfileRepository;
import com.matrimony.site.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    ProfileRepository profileRepository;

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        Long profileId = profileRepository.findByUserId(user.getId())
                .map(Profile::getId)
                .orElse(null);

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getProfileFor(),
                user.getRole(),
                profileId,
                profileId == null ? null : "/profile/photo/" + profileId,
                Boolean.TRUE.equals(user.getEmailVerified()),
                user.getEmailVerifiedAt()
        );
    }
}
