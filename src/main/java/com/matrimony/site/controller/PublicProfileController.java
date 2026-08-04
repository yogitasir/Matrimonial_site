package com.matrimony.site.controller;

import com.matrimony.site.dto.FullProfileResponse;
import com.matrimony.site.dto.PagedProfileResponse;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import com.matrimony.site.serviceImpl.ConnectedProfileService;
import com.matrimony.site.serviceImpl.ProfileSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/profiles")
public class PublicProfileController {

    @Autowired
    private ProfileSearchService profileSearchService;

    @Autowired
    private ConnectedProfileService connectedProfileService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/search")
    public PagedProfileResponse searchProfiles(
            @RequestParam(required = false) String lookingFor,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String community,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size) {

        return profileSearchService.searchProfiles(
                lookingFor, minAge, maxAge, community, location, sort, page, size);
    }

    @GetMapping("/{profileId}/full")
    public ResponseEntity<?> getFullProfile(Authentication authentication, @PathVariable Long profileId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("message", "Please log in to view this profile"));
        }

        User viewer = userRepository.findByEmail(authentication.getName()).orElse(null);
        if (viewer == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Please log in to view this profile"));
        }

        return connectedProfileService.getFullProfile(viewer.getId(), profileId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(403).body(Map.of(
                        "message",
                        "Full profile is available only after your connection request is accepted"
                )));
    }
}
