package com.matrimony.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WebSocketChatPayload {
    private Long conversationId;
    private String content;
}
