package com.matrimony.site.serviceImpl;

import com.matrimony.site.dto.ChatMessageResponse;
import com.matrimony.site.dto.ConversationResponse;
import com.matrimony.site.entity.ChatMessage;
import com.matrimony.site.entity.ConnectionRequestStatus;
import com.matrimony.site.entity.Conversation;
import com.matrimony.site.entity.ConversationReadState;
import com.matrimony.site.entity.Profile;
import com.matrimony.site.entity.User;

import java.time.LocalDateTime;
import com.matrimony.site.repository.ChatMessageRepository;
import com.matrimony.site.repository.ConversationReadStateRepository;
import com.matrimony.site.repository.ConversationRepository;
import com.matrimony.site.repository.ProfileRepository;
import com.matrimony.site.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ChatService {

    @Value("${app.chat.max-messages:5}")
    private int maxMessagesPerChat;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private ConversationReadStateRepository conversationReadStateRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ConversationResponse> getConversations(Long userId) {
        return conversationRepository.findAllForUser(userId).stream()
                .map(conversation -> toConversationResponse(conversation, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getMessages(Long conversationId, Long userId) {
        Conversation conversation = getConversationForUser(conversationId, userId);
        ensureAccepted(conversation);

        return chatMessageRepository.findByConversationId(conversationId).stream()
                .map(message -> toMessageResponse(message, userId))
                .toList();
    }

    public ChatMessageResponse sendMessage(Long conversationId, Long userId, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }

        Conversation conversation = getConversationForUser(conversationId, userId);
        ensureAccepted(conversation);

        long messageCount = chatMessageRepository.countByConversation(conversation);
        if (messageCount >= maxMessagesPerChat) {
            throw new IllegalArgumentException(
                    "Message limit reached. You can send up to " + maxMessagesPerChat + " messages in this chat.");
        }

        User sender = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        ChatMessage message = new ChatMessage();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(content.trim());

        return toMessageResponse(chatMessageRepository.save(message), userId);
    }

    public void markConversationRead(Long conversationId, Long userId) {
        Conversation conversation = getConversationForUser(conversationId, userId);
        User user = userRepository.findById(userId).orElseThrow();

        ConversationReadState state = conversationReadStateRepository
                .findByUserAndConversation(user, conversation)
                .orElseGet(() -> {
                    ConversationReadState created = new ConversationReadState();
                    created.setUser(user);
                    created.setConversation(conversation);
                    return created;
                });

        state.setLastReadAt(LocalDateTime.now());
        conversationReadStateRepository.save(state);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long conversationId, Long userId) {
        Conversation conversation = conversationRepository.findById(conversationId).orElse(null);
        if (conversation == null || !conversation.involves(userId)) {
            return 0;
        }

        User user = userRepository.findById(userId).orElseThrow();
        LocalDateTime lastReadAt = conversationReadStateRepository
                .findByUserAndConversation(user, conversation)
                .map(ConversationReadState::getLastReadAt)
                .orElse(null);

        return chatMessageRepository.countUnreadForUser(conversationId, userId, lastReadAt);
    }

    @Transactional(readOnly = true)
    public long getTotalUnreadCount(Long userId) {
        return conversationRepository.findAllForUser(userId).stream()
                .mapToLong(conversation -> getUnreadCount(conversation.getId(), userId))
                .sum();
    }

    private Conversation getConversationForUser(Long conversationId, Long userId) {
        Conversation conversation = conversationRepository.findByIdWithUsers(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

        if (!conversation.involves(userId)) {
            throw new IllegalArgumentException("You are not part of this conversation");
        }

        return conversation;
    }

    private void ensureAccepted(Conversation conversation) {
        if (conversation.getConnectionRequest().getStatus() != ConnectionRequestStatus.ACCEPTED) {
            throw new IllegalArgumentException("Chat is available only after the request is accepted");
        }
    }

    private ConversationResponse toConversationResponse(Conversation conversation, Long userId) {
        User otherUser = conversation.getOtherUser(userId);
        Long otherProfileId = profileRepository.findByUserId(otherUser.getId())
                .map(Profile::getId)
                .orElse(null);

        long messageCount = chatMessageRepository.countByConversation(conversation);
        String lastMessage = chatMessageRepository.findByConversationId(conversation.getId()).stream()
                .reduce((first, second) -> second)
                .map(ChatMessage::getContent)
                .orElse(null);

        return new ConversationResponse(
                conversation.getId(),
                otherUser.getId(),
                otherProfileId,
                otherUser.getFirstName() + " " + otherUser.getLastName(),
                otherProfileId == null ? null : "/profile/photo/" + otherProfileId,
                conversation.getCreatedAt(),
                messageCount,
                maxMessagesPerChat,
                messageCount < maxMessagesPerChat,
                lastMessage,
                getUnreadCount(conversation.getId(), userId)
        );
    }

    private ChatMessageResponse toMessageResponse(ChatMessage message, Long currentUserId) {
        User sender = message.getSender();
        Long senderProfileId = profileRepository.findByUserId(sender.getId())
                .map(Profile::getId)
                .orElse(null);

        return new ChatMessageResponse(
                message.getId(),
                message.getConversation().getId(),
                sender.getId(),
                sender.getFirstName() + " " + sender.getLastName(),
                senderProfileId == null ? null : "/profile/photo/" + senderProfileId,
                message.getContent(),
                message.getSentAt(),
                sender.getId().equals(currentUserId)
        );
    }
}
