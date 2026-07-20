package com.toeic.platform.modules.chat.dto.response;

import com.toeic.platform.modules.auth.enumeration.UserRole;
import com.toeic.platform.modules.chat.enumeration.ChatConversationType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class ChatConversationResponse {
    private Long conversationId;
    private ChatConversationType conversationType;
    private Integer participantUserId;
    private String participantName;
    private String participantEmail;
    private UserRole participantRole;
    private String groupName;
    private String groupAvatarUrl;
    private Integer ownerUserId;
    private long memberCount;
    private List<ChatConversationMemberResponse> members;
    private String lastMessage;
    private LocalDateTime lastMessageAt;
    private long unreadCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
