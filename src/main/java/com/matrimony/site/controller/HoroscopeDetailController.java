package com.matrimony.site.controller;

import com.matrimony.site.entity.HoroscopeDetail;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import com.matrimony.site.serviceImpl.HoroscopeDetailServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/horoscope")
public class HoroscopeDetailController {

    @Autowired
    private HoroscopeDetailServiceImpl horoscopeDetailService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<HoroscopeDetail> createHoroscopeDetail(
            Authentication authentication,
            @ModelAttribute HoroscopeDetail horoscopeDetail,
            @RequestParam(value = "kundliFile", required = false) MultipartFile kundliFile) {
        User user = getCurrentUser(authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(horoscopeDetailService.saveHoroscopeDetail(horoscopeDetail, user, kundliFile));
    }

    @GetMapping
    public ResponseEntity<List<HoroscopeDetail>> getMyHoroscopeDetails(Authentication authentication) {
        User user = getCurrentUser(authentication);
        return ResponseEntity.ok(horoscopeDetailService.getHoroscopeDetailsByUser(user.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateHoroscopeDetail(
            Authentication authentication,
            @PathVariable Long id,
            @ModelAttribute HoroscopeDetail horoscopeDetail,
            @RequestParam(value = "kundliFile", required = false) MultipartFile kundliFile) {
        User user = getCurrentUser(authentication);
        HoroscopeDetail updated = horoscopeDetailService.updateHoroscopeDetail(id, horoscopeDetail, user, kundliFile);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Horoscope detail not found or not owned by current user"));
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteHoroscopeDetail(Authentication authentication, @PathVariable Long id) {
        User user = getCurrentUser(authentication);
        boolean deleted = horoscopeDetailService.deleteHoroscopeDetail(id, user);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Horoscope detail not found or not owned by current user"));
        }
        return ResponseEntity.ok(Map.of("message", "Horoscope detail deleted successfully"));
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
