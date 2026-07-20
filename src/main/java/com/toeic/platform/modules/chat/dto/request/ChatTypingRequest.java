package com.toeic.platform.modules.chat.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatTypingRequest {
    private Long conversationId;

    @JsonProperty("isTyping")
    @JsonAlias("typing")
    private boolean typing;
}
