package com.toeic.platform.modules.chat.dto.response;

import com.toeic.platform.modules.chat.enumeration.ChatMessageStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ChatMessageResponse {
    private Long messageId;
    private Long conversationId;
    private Integer senderId;
    private String senderName;
    private Integer receiverId;
    private String text;
    private String imageUrl;
    private ChatMessageStatus status;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;
    private boolean mine;
}
