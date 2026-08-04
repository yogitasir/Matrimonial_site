package com.matrimony.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConversationMetaUpdate {
    private Long conversationId;
    private String type;
}
