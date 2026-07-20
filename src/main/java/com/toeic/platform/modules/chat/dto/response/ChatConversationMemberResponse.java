package com.toeic.platform.modules.chat.dto.response;

import com.toeic.platform.modules.auth.enumeration.UserRole;
import com.toeic.platform.modules.chat.enumeration.ChatConversationMemberRole;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ChatConversationMemberResponse {
    private Integer userId;
    private String fullName;
    private String email;
    private UserRole userRole;
    private ChatConversationMemberRole memberRole;
    private LocalDateTime lastReadAt;
}
