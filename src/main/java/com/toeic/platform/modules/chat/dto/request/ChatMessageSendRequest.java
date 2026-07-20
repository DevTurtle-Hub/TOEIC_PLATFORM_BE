package com.toeic.platform.modules.chat.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessageSendRequest {
    private Long conversationId;
    private Integer recipientUserId;
    private String text;
    private String imageUrl;
}
