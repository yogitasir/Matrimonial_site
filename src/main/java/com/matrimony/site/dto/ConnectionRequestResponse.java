package com.matrimony.site.dto;

import com.matrimony.site.entity.ConnectionRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ConnectionRequestResponse {
    private Long id;
    private Long senderUserId;
    private Long receiverUserId;
    private Long senderProfileId;
    private Long receiverProfileId;
    private String senderName;
    private String receiverName;
    private String senderPhotoUrl;
    private String receiverPhotoUrl;
    private ConnectionRequestStatus status;
    private String message;
    private String direction;
    private LocalDateTime createdAt;
    private Long conversationId;
}
