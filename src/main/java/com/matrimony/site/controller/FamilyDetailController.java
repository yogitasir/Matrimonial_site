package com.matrimony.site.controller;

import com.matrimony.site.entity.FamilyDetail;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import com.matrimony.site.serviceImpl.FamilyDetailServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/family")
public class FamilyDetailController {

    @Autowired
    private FamilyDetailServiceImpl familyDetailService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<FamilyDetail> createFamilyDetail(Authentication authentication, @RequestBody FamilyDetail familyDetail) {
        User user = getCurrentUser(authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(familyDetailService.saveFamilyDetail(familyDetail, user));
    }

    @GetMapping
    public ResponseEntity<List<FamilyDetail>> getMyFamilyDetails(Authentication authentication) {
        User user = getCurrentUser(authentication);
        return ResponseEntity.ok(familyDetailService.getFamilyDetailsByUser(user.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFamilyDetail(Authentication authentication, @PathVariable Long id, @RequestBody FamilyDetail familyDetail) {
        User user = getCurrentUser(authentication);
        FamilyDetail updated = familyDetailService.updateFamilyDetail(id, familyDetail, user);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Family detail not found or not owned by current user"));
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFamilyDetail(Authentication authentication, @PathVariable Long id) {
        User user = getCurrentUser(authentication);
        boolean deleted = familyDetailService.deleteFamilyDetail(id, user);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Family detail not found or not owned by current user"));
        }
        return ResponseEntity.ok(Map.of("message", "Family detail deleted successfully"));
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
