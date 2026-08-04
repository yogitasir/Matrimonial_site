package com.matrimony.site.controller;

import com.matrimony.site.dto.ConnectionRequestResponse;
import com.matrimony.site.dto.ConnectionStatsResponse;
import com.matrimony.site.dto.SendConnectionRequestDto;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import com.matrimony.site.serviceImpl.ConnectionRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/connection-requests")
public class ConnectionRequestController {

    @Autowired
    private ConnectionRequestService connectionRequestService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> sendRequest(@RequestBody SendConnectionRequestDto dto,
                                         Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            ConnectionRequestResponse response = connectionRequestService.sendRequest(
                    user.getId(), dto.getProfileId(), dto.getMessage());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/resend")
    public ResponseEntity<?> resendRequest(@RequestBody SendConnectionRequestDto dto,
                                           Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            ConnectionRequestResponse response = connectionRequestService.resendRequest(
                    user.getId(), dto.getProfileId(), dto.getMessage());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/incoming")
    public List<ConnectionRequestResponse> incoming(Authentication authentication) {
        return connectionRequestService.getIncomingRequests(getCurrentUser(authentication).getId());
    }

    @GetMapping("/outgoing")
    public List<ConnectionRequestResponse> outgoing(Authentication authentication) {
        return connectionRequestService.getOutgoingRequests(getCurrentUser(authentication).getId());
    }

    @GetMapping("/recent")
    public List<ConnectionRequestResponse> recent(Authentication authentication) {
        return connectionRequestService.getRecentRequests(getCurrentUser(authentication).getId());
    }

    @GetMapping("/stats")
    public ConnectionStatsResponse stats(Authentication authentication) {
        return connectionRequestService.getStats(getCurrentUser(authentication).getId());
    }

    @GetMapping("/status/profile/{profileId}")
    public ResponseEntity<?> statusForProfile(@PathVariable Long profileId,
                                              Authentication authentication) {
        return connectionRequestService.getRequestStatusBetweenUsers(
                        getCurrentUser(authentication).getId(), profileId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<?> accept(@PathVariable Long id, Authentication authentication) {
        try {
            return ResponseEntity.ok(connectionRequestService.acceptRequest(
                    id, getCurrentUser(authentication).getId()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id, Authentication authentication) {
        try {
            return ResponseEntity.ok(connectionRequestService.rejectRequest(
                    id, getCurrentUser(authentication).getId()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
