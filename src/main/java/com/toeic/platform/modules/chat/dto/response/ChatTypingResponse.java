package com.toeic.platform.modules.chat.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatTypingResponse {
    private Long conversationId;
    private Integer senderId;

    @JsonProperty("isTyping")
    private boolean typing;
}
