package com.toeic.platform.modules.chat.mapper;

import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.chat.dto.response.ChatConversationMemberResponse;
import com.toeic.platform.modules.chat.dto.response.ChatConversationResponse;
import com.toeic.platform.modules.chat.dto.response.ChatMessageResponse;
import com.toeic.platform.modules.chat.entity.ChatConversation;
import com.toeic.platform.modules.chat.entity.ChatConversationMember;
import com.toeic.platform.modules.chat.entity.ChatMessage;
import com.toeic.platform.modules.chat.enumeration.ChatConversationType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ChatMapper {

    public ChatConversationResponse toConversationResponse(
            ChatConversation conversation,
            Integer currentUserId,
            long unreadCount
    ) {
        return toConversationResponse(conversation, currentUserId, unreadCount, 0, null);
    }

    public ChatConversationResponse toConversationResponse(
            ChatConversation conversation,
            Integer currentUserId,
            long unreadCount,
            long memberCount,
            List<ChatConversationMemberResponse> members
    ) {
        User participant = resolveOtherParticipant(conversation, currentUserId);
        return ChatConversationResponse.builder()
                .conversationId(conversation.getConversationId())
                .conversationType(conversation.getType())
                .participantUserId(participant == null ? null : participant.getUserId())
                .participantName(participant == null ? null : participant.getFullName())
                .participantEmail(participant == null ? null : participant.getEmail())
                .participantRole(participant == null ? null : participant.getRole())
                .groupName(conversation.getGroupName())
                .groupAvatarUrl(conversation.getGroupAvatarUrl())
                .ownerUserId(conversation.getOwner() == null ? null : conversation.getOwner().getUserId())
                .memberCount(memberCount)
                .members(members)
                .lastMessage(conversation.getLastMessage())
                .lastMessageAt(conversation.getLastMessageAt())
                .unreadCount(unreadCount)
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .build();
    }

    public ChatConversationMemberResponse toMemberResponse(ChatConversationMember member) {
        User user = member.getUser();
        return ChatConversationMemberResponse.builder()
                .userId(user == null ? null : user.getUserId())
                .fullName(user == null ? null : user.getFullName())
                .email(user == null ? null : user.getEmail())
                .userRole(user == null ? null : user.getRole())
                .memberRole(member.getRole())
                .lastReadAt(member.getLastReadAt())
                .build();
    }

    public ChatMessageResponse toMessageResponse(ChatMessage message, Integer currentUserId) {
        User sender = message.getSender();
        User receiver = message.getReceiver();
        Integer senderId = sender == null ? null : sender.getUserId();
        return ChatMessageResponse.builder()
                .messageId(message.getMessageId())
                .conversationId(message.getConversation() == null ? null : message.getConversation().getConversationId())
                .senderId(senderId)
                .senderName(sender == null ? null : sender.getFullName())
                .receiverId(receiver == null ? null : receiver.getUserId())
                .text(message.getText())
                .imageUrl(message.getImageUrl())
                .status(message.getStatus())
                .readAt(message.getReadAt())
                .createdAt(message.getCreatedAt())
                .mine(currentUserId != null && currentUserId.equals(senderId))
                .build();
    }

    private User resolveOtherParticipant(ChatConversation conversation, Integer currentUserId) {
        if (conversation.getType() == ChatConversationType.GROUP) {
            return null;
        }
        User participantOne = conversation.getParticipantOne();
        User participantTwo = conversation.getParticipantTwo();
        if (participantOne != null && participantOne.getUserId().equals(currentUserId)) {
            return participantTwo;
        }
        return participantOne;
    }
}
