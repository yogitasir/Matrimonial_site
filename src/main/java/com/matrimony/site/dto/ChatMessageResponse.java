package com.matrimony.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ChatMessageResponse {
    private Long id;
    private Long conversationId;
    private Long senderUserId;
    private String senderName;
    private String senderPhotoUrl;
    private String content;
    private LocalDateTime sentAt;
    private boolean mine;
}
