package com.matrimony.site.serviceImpl;

import com.matrimony.site.dto.NotificationSummaryResponse;
import com.matrimony.site.entity.ConnectionRequestStatus;
import com.matrimony.site.repository.ConnectionRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class NotificationService {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ConnectionRequestRepository connectionRequestRepository;

    public NotificationSummaryResponse getSummary(Long userId) {
        long unreadMessages = chatService.getTotalUnreadCount(userId);
        long pendingIncoming = connectionRequestRepository.findIncoming(
                userId, ConnectionRequestStatus.PENDING).size();

        return new NotificationSummaryResponse(
                unreadMessages,
                pendingIncoming,
                unreadMessages + pendingIncoming
        );
    }
}
