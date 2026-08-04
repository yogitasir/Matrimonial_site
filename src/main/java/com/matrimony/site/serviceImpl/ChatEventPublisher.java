package com.matrimony.site.serviceImpl;

import com.matrimony.site.dto.ChatMessageResponse;
import com.matrimony.site.dto.ConnectionRequestResponse;
import com.matrimony.site.dto.ConversationMetaUpdate;
import com.matrimony.site.dto.NotificationSummaryResponse;
import com.matrimony.site.entity.User;
import com.matrimony.site.repository.ConversationRepository;
import com.matrimony.site.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class ChatEventPublisher {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailNotificationService emailNotificationService;

    @Autowired
    private NotificationService notificationService;

    public void publishChatMessage(ChatMessageResponse message) {
        messagingTemplate.convertAndSend(
                "/topic/conversations/" + message.getConversationId(), message);

        conversationRepository.findByIdWithUsers(message.getConversationId()).ifPresent(conversation -> {
            User recipient = conversation.getOtherUser(message.getSenderUserId());
            if (recipient != null) {
                messagingTemplate.convertAndSend(
                        "/topic/user/" + recipient.getId() + "/messages", message);
                publishNotificationSummary(recipient.getId());
                userRepository.findById(message.getSenderUserId()).ifPresent(sender ->
                        emailNotificationService.notifyNewChatMessage(
                                recipient, sender, truncate(message.getContent())));
            }
        });
    }

    public void publishConversationUpdate(Long conversationId) {
        messagingTemplate.convertAndSend(
                "/topic/conversations/" + conversationId + "/meta",
                new ConversationMetaUpdate(conversationId, "CONVERSATION_UPDATED"));
    }

    public void publishConnectionRequest(ConnectionRequestResponse request) {
        messagingTemplate.convertAndSend(
                "/topic/user/" + request.getReceiverUserId() + "/requests", request);
        publishNotificationSummary(request.getReceiverUserId());
    }

    public void publishRequestUpdate(ConnectionRequestResponse request) {
        messagingTemplate.convertAndSend(
                "/topic/user/" + request.getSenderUserId() + "/requests", request);
        messagingTemplate.convertAndSend(
                "/topic/user/" + request.getReceiverUserId() + "/requests", request);
        publishNotificationSummary(request.getSenderUserId());
        publishNotificationSummary(request.getReceiverUserId());
    }

    public void publishNotificationSummary(Long userId) {
        messagingTemplate.convertAndSend(
                "/topic/user/" + userId + "/notifications",
                notificationService.getSummary(userId));
    }

    public void publishNotificationSummary(Long userId, NotificationSummaryResponse summary) {
        messagingTemplate.convertAndSend("/topic/user/" + userId + "/notifications", summary);
    }

    private String truncate(String content) {
        if (content == null) {
            return "";
        }
        return content.length() > 80 ? content.substring(0, 77) + "..." : content;
    }
}
