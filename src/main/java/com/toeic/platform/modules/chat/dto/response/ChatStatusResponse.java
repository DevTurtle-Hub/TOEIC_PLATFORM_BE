package com.toeic.platform.modules.chat.dto.response;

import com.toeic.platform.modules.chat.enumeration.ChatMessageStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ChatStatusResponse {
    private Long conversationId;
    private ChatMessageStatus status;
    private Integer readerId;
    private int updatedCount;
    private LocalDateTime readAt;
}
