package com.matrimony.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConnectionStatsResponse {
    private long pendingIncoming;
    private long pendingOutgoing;
    private long activeConversations;
    private int maxPendingOutgoing;
    private int maxMessagesPerChat;
}
