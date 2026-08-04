package com.matrimony.site.controller;

import com.matrimony.site.dto.ChatMessageResponse;
import com.matrimony.site.dto.WebSocketChatPayload;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.UserRepository;
import com.matrimony.site.serviceImpl.ChatEventPublisher;
import com.matrimony.site.serviceImpl.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatWebSocketController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ChatEventPublisher chatEventPublisher;

    @Autowired
    private UserRepository userRepository;

    @MessageMapping("/chat.send")
    public void sendChatMessage(@Payload WebSocketChatPayload payload, Principal principal) {
        User user = userRepository.findByEmail(principal.getName()).orElseThrow();
        ChatMessageResponse response = chatService.sendMessage(
                payload.getConversationId(), user.getId(), payload.getContent());
        chatEventPublisher.publishChatMessage(response);
        chatEventPublisher.publishConversationUpdate(response.getConversationId());
    }
}
