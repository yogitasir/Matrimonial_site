package com.matrimony.site.controller;

import com.matrimony.site.dto.ChatMessageResponse;
import com.matrimony.site.dto.ConversationResponse;
import com.matrimony.site.dto.NotificationSummaryResponse;
import com.matrimony.site.dto.SendMessageDto;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import com.matrimony.site.serviceImpl.ChatEventPublisher;
import com.matrimony.site.serviceImpl.ChatService;
import com.matrimony.site.serviceImpl.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conversations")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ChatEventPublisher chatEventPublisher;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public List<ConversationResponse> listConversations(Authentication authentication) {
        return chatService.getConversations(getCurrentUser(authentication).getId());
    }

    @GetMapping("/{id}/messages")
    public List<ChatMessageResponse> getMessages(@PathVariable Long id, Authentication authentication) {
        return chatService.getMessages(id, getCurrentUser(authentication).getId());
    }

    @PostMapping("/{id}/read")
    public NotificationSummaryResponse markRead(@PathVariable Long id, Authentication authentication) {
        User user = getCurrentUser(authentication);
        chatService.markConversationRead(id, user.getId());
        NotificationSummaryResponse summary = notificationService.getSummary(user.getId());
        chatEventPublisher.publishNotificationSummary(user.getId(), summary);
        return summary;
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<?> sendMessage(@PathVariable Long id,
                                         @RequestBody SendMessageDto dto,
                                         Authentication authentication) {
        try {
            ChatMessageResponse response = chatService.sendMessage(
                    id, getCurrentUser(authentication).getId(), dto.getContent());
            chatEventPublisher.publishChatMessage(response);
            chatEventPublisher.publishConversationUpdate(id);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }
}
