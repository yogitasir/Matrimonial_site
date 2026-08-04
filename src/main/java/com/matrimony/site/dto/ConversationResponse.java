package com.matrimony.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ConversationResponse {
    private Long id;
    private Long otherUserId;
    private Long otherProfileId;
    private String otherUserName;
    private String otherPhotoUrl;
    private LocalDateTime createdAt;
    private long messageCount;
    private int maxMessages;
    private boolean canSendMessage;
    private String lastMessage;
    private long unreadCount;
}
