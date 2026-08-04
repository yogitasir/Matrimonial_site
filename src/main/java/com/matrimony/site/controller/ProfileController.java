package com.matrimony.site.controller;

import java.beans.PropertyEditorSupport;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.matrimony.site.entity.Profile;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import com.matrimony.site.util.ProfileUtil;

@RestController
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private ProfileUtil profileService;

    @Autowired
    private UserRepository userRepository;

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                setValue(text == null || text.isBlank() ? null : text.trim());
            }
        });
        binder.registerCustomEditor(Integer.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.isBlank()) {
                    setValue(null);
                } else {
                    setValue(Integer.valueOf(text));
                }
            }
        });
        binder.registerCustomEditor(Boolean.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.isBlank()) {
                    setValue(null);
                } else {
                    setValue(Boolean.valueOf(text));
                }
            }
        });
    }

    /** CREATE */
    @PostMapping("/save")
    public ResponseEntity<?> saveProfile(
            Authentication authentication,
            @ModelAttribute Profile profile,
            @RequestParam(value = "photoFile", required = false) MultipartFile photo,
            @RequestParam(value = "aadhaarFile", required = false) MultipartFile aadhaarFile,
            @RequestParam(value = "panFile", required = false) MultipartFile panFile) {

        User user = getCurrentUser(authentication);
        Profile saved = profileService.saveProfile(profile, user, photo, aadhaarFile, panFile);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /** READ OWN PROFILE LIST (0 or 1 profile per account) */
    @GetMapping
    public ResponseEntity<List<Profile>> getMyProfiles(Authentication authentication) {
        User user = getCurrentUser(authentication);
        return profileService.getProfileByUserId(user.getId())
                .map(profile -> ResponseEntity.ok(List.of(profile)))
                .orElse(ResponseEntity.ok(List.of()));
    }

    /** READ OWN PROFILE */
    @GetMapping("/me")
    public ResponseEntity<Profile> getMyProfile(Authentication authentication) {
        User user = getCurrentUser(authentication);
        return profileService.getProfileByUserId(user.getId())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** READ BY ID — own profile only */
    @GetMapping("/{id}")
    public ResponseEntity<?> getProfileById(Authentication authentication, @PathVariable Long id) {
        User user = getCurrentUser(authentication);
        Profile profile = profileService.getProfileById(id);
        if (profile == null) {
            return ResponseEntity.notFound().build();
        }
        return profileService.getOwnedProfileById(id, user.getId())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "You can only view your own profile.")));
    }

    /** UPDATE */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProfile(
            Authentication authentication,
            @PathVariable Long id,
            @ModelAttribute Profile profile,
            @RequestParam(value = "photoFile", required = false) MultipartFile photo,
            @RequestParam(value = "aadhaarFile", required = false) MultipartFile aadhaarPdf,
            @RequestParam(value = "panFile", required = false) MultipartFile panPdf) {

        User user = getCurrentUser(authentication);
        Profile updated = profileService.updateProfile(id, profile, user, photo, aadhaarPdf, panPdf);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Profile not found or you don't have permission to update it."));
        }
        return ResponseEntity.ok(updated);
    }

    /** DELETE */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProfile(Authentication authentication, @PathVariable Long id) {
        User user = getCurrentUser(authentication);
        boolean deleted = profileService.deleteProfile(id, user);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Profile not found or you don't have permission to delete it."));
        }
        return ResponseEntity.ok(Map.of("message", "Profile deleted successfully"));
    }

    /** READ PHOTO */
    @GetMapping("/photo/{id}")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Long id) {
        Profile profile = profileService.getProfileById(id);
        if (profile == null || profile.getPhoto() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(profile.getPhotoType()))
                .body(profile.getPhoto());
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
