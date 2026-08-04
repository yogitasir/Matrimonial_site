package com.matrimony.site.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NotificationSummaryResponse {
    private long unreadMessages;
    private long pendingIncomingRequests;
    private long totalBadgeCount;
}
