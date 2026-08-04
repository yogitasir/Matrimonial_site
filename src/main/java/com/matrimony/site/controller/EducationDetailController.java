package com.matrimony.site.controller;

import com.matrimony.site.entity.EducationDetail;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import com.matrimony.site.serviceImpl.EducationDetailServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/education")
public class EducationDetailController {

    @Autowired
    private EducationDetailServiceImpl educationDetailService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<EducationDetail> createEducationDetail(Authentication authentication, @RequestBody EducationDetail educationDetail) {
        User user = getCurrentUser(authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(educationDetailService.saveEducationDetail(educationDetail, user));
    }

    @GetMapping
    public ResponseEntity<List<EducationDetail>> getMyEducationDetails(Authentication authentication) {
        User user = getCurrentUser(authentication);
        return ResponseEntity.ok(educationDetailService.getEducationDetailsByUser(user.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEducationDetail(Authentication authentication, @PathVariable Long id, @RequestBody EducationDetail educationDetail) {
        User user = getCurrentUser(authentication);
        EducationDetail updated = educationDetailService.updateEducationDetail(id, educationDetail, user);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Education detail not found or not owned by current user"));
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEducationDetail(Authentication authentication, @PathVariable Long id) {
        User user = getCurrentUser(authentication);
        boolean deleted = educationDetailService.deleteEducationDetail(id, user);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Education detail not found or not owned by current user"));
        }
        return ResponseEntity.ok(Map.of("message", "Education detail deleted successfully"));
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
