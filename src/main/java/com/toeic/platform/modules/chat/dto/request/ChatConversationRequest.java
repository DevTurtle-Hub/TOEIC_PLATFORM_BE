package com.toeic.platform.modules.chat.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatConversationRequest {
    @NotNull(message = "participantUserId is required")
    private Integer participantUserId;
}
