package com.toeic.platform.modules.chat.service;

import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.modules.chat.dto.request.ChatGroupCreateRequest;
import com.toeic.platform.modules.chat.dto.request.ChatGroupMembersRequest;
import com.toeic.platform.modules.chat.dto.request.ChatGroupUpdateRequest;
import com.toeic.platform.modules.chat.dto.request.ChatMessageSendRequest;
import com.toeic.platform.modules.chat.dto.request.ChatTypingRequest;
import com.toeic.platform.modules.chat.dto.response.ChatConversationResponse;
import com.toeic.platform.modules.chat.dto.response.ChatImageUploadResponse;
import com.toeic.platform.modules.chat.dto.response.ChatMessageResponse;
import com.toeic.platform.modules.chat.dto.response.ChatStatusResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ChatService {
    ChatImageUploadResponse uploadImage(MultipartFile file);

    ChatConversationResponse getOrCreateConversation(Integer participantUserId);

    ChatConversationResponse createGroup(ChatGroupCreateRequest request);

    ChatConversationResponse updateGroup(Long conversationId, ChatGroupUpdateRequest request);

    ChatConversationResponse addGroupMembers(Long conversationId, ChatGroupMembersRequest request);

    ChatConversationResponse removeGroupMember(Long conversationId, Integer memberUserId);

    void leaveGroup(Long conversationId);

    void deleteGroup(Long conversationId);

    ChatConversationResponse getConversationDetail(Long conversationId);

    PageResponse<ChatConversationResponse> getMyConversations(int page, int size);

    PageResponse<ChatMessageResponse> getConversationMessages(Long conversationId, int page, int size);

    ChatMessageResponse sendMessage(ChatMessageSendRequest request, Integer senderUserId);

    void sendTyping(ChatTypingRequest request, Integer senderUserId);

    ChatStatusResponse markConversationAsRead(Long conversationId);
}
