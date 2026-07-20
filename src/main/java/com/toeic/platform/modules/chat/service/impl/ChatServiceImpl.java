package com.toeic.platform.modules.chat.service.impl;

import com.toeic.platform.common.dto.response.FileUploadResponse;
import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.service.CloudinaryUploadService;
import com.toeic.platform.common.utils.SecurityUtil;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.repository.UserRepository;
import com.toeic.platform.modules.chat.dto.request.ChatGroupCreateRequest;
import com.toeic.platform.modules.chat.dto.request.ChatGroupMembersRequest;
import com.toeic.platform.modules.chat.dto.request.ChatGroupUpdateRequest;
import com.toeic.platform.modules.chat.dto.request.ChatMessageSendRequest;
import com.toeic.platform.modules.chat.dto.request.ChatTypingRequest;
import com.toeic.platform.modules.chat.dto.response.ChatConversationMemberResponse;
import com.toeic.platform.modules.chat.dto.response.ChatConversationResponse;
import com.toeic.platform.modules.chat.dto.response.ChatImageUploadResponse;
import com.toeic.platform.modules.chat.dto.response.ChatMessageResponse;
import com.toeic.platform.modules.chat.dto.response.ChatStatusResponse;
import com.toeic.platform.modules.chat.dto.response.ChatTypingResponse;
import com.toeic.platform.modules.chat.entity.ChatConversation;
import com.toeic.platform.modules.chat.entity.ChatConversationMember;
import com.toeic.platform.modules.chat.entity.ChatMessage;
import com.toeic.platform.modules.chat.enumeration.ChatConversationMemberRole;
import com.toeic.platform.modules.chat.enumeration.ChatConversationType;
import com.toeic.platform.modules.chat.enumeration.ChatMessageStatus;
import com.toeic.platform.modules.chat.mapper.ChatMapper;
import com.toeic.platform.modules.chat.repository.ChatConversationMemberRepository;
import com.toeic.platform.modules.chat.repository.ChatConversationRepository;
import com.toeic.platform.modules.chat.repository.ChatMessageRepository;
import com.toeic.platform.modules.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private static final String CHAT_MESSAGE_DESTINATION = "/queue/chat/messages";
    private static final String CHAT_TYPING_DESTINATION = "/queue/chat/typing";
    private static final String CHAT_STATUS_DESTINATION = "/queue/chat/status";
    private static final Duration TYPING_IDLE_TIMEOUT = Duration.ofSeconds(2);

    private final ChatConversationRepository conversationRepository;
    private final ChatConversationMemberRepository memberRepository;
    private final ChatMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChatMapper chatMapper;
    private final CloudinaryUploadService cloudinaryUploadService;
    private final SimpMessagingTemplate messagingTemplate;
    @Qualifier("chatTaskScheduler")
    private final TaskScheduler chatTaskScheduler;
    private final Map<String, ScheduledFuture<?>> typingTimeouts = new ConcurrentHashMap<>();

    @Override
    public ChatImageUploadResponse uploadImage(MultipartFile file) {
        FileUploadResponse upload = cloudinaryUploadService.uploadImage(file);
        return ChatImageUploadResponse.builder()
                .imageUrl(upload.getSecureUrl())
                .build();
    }

    @Override
    @Transactional
    public ChatConversationResponse getOrCreateConversation(Integer participantUserId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        ChatConversation conversation = getOrCreateConversation(currentUserId, participantUserId);
        return toConversationResponse(conversation, currentUserId);
    }

    @Override
    @Transactional
    public ChatConversationResponse createGroup(ChatGroupCreateRequest request) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        User owner = getUser(currentUserId);

        ChatConversation conversation = conversationRepository.saveAndFlush(ChatConversation.builder()
                .type(ChatConversationType.GROUP)
                .groupName(normalizeRequiredText(request.getGroupName(), "groupName is required."))
                .groupAvatarUrl(normalizeText(request.getGroupAvatarUrl()))
                .owner(owner)
                .build());

        Set<Integer> memberUserIds = normalizeMemberUserIds(request.getMemberUserIds(), currentUserId);
        memberRepository.save(ChatConversationMember.builder()
                .conversation(conversation)
                .user(owner)
                .role(ChatConversationMemberRole.OWNER)
                .lastReadAt(LocalDateTime.now())
                .build());
        memberUserIds.forEach(userId -> memberRepository.save(ChatConversationMember.builder()
                .conversation(conversation)
                .user(getUser(userId))
                .role(ChatConversationMemberRole.MEMBER)
                .build()));

        return toConversationResponse(conversation, currentUserId, true);
    }

    @Override
    @Transactional
    public ChatConversationResponse updateGroup(Long conversationId, ChatGroupUpdateRequest request) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        ChatConversation conversation = getConversation(conversationId);
        validateGroupOwner(conversation, currentUserId, "Only group owner can update this group.");

        if (StringUtils.hasText(request.getGroupName())) {
            conversation.setGroupName(normalizeRequiredText(request.getGroupName(), "groupName is required."));
        }
        if (request.getGroupAvatarUrl() != null) {
            conversation.setGroupAvatarUrl(normalizeText(request.getGroupAvatarUrl()));
        }

        return toConversationResponse(conversationRepository.save(conversation), currentUserId, true);
    }

    @Override
    @Transactional
    public ChatConversationResponse addGroupMembers(Long conversationId, ChatGroupMembersRequest request) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        ChatConversation conversation = getConversation(conversationId);
        validateGroupOwner(conversation, currentUserId, "Only group owner can add members.");

        Set<Integer> memberUserIds = normalizeMemberUserIds(request.getMemberUserIds(), currentUserId);
        memberUserIds.stream()
                .filter(userId -> !memberRepository.existsByConversationConversationIdAndUserUserId(conversationId, userId))
                .forEach(userId -> memberRepository.save(ChatConversationMember.builder()
                        .conversation(conversation)
                        .user(getUser(userId))
                        .role(ChatConversationMemberRole.MEMBER)
                        .build()));

        return toConversationResponse(conversation, currentUserId, true);
    }

    @Override
    @Transactional
    public ChatConversationResponse removeGroupMember(Long conversationId, Integer memberUserId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        ChatConversation conversation = getConversation(conversationId);
        validateGroupOwner(conversation, currentUserId, "Only group owner can remove members.");

        if (memberUserId == null) {
            throw new AppException(ErrorCode.CHAT_MESSAGE_INVALID, "memberUserId is required.");
        }
        if (conversation.getOwner() != null && conversation.getOwner().getUserId().equals(memberUserId)) {
            throw new AppException(ErrorCode.CHAT_MESSAGE_INVALID, "Group owner cannot be removed. Delete the group instead.");
        }

        if (!memberRepository.existsByConversationConversationIdAndUserUserId(conversationId, memberUserId)) {
            throw new AppException(ErrorCode.CHAT_MESSAGE_INVALID, "User is not a member of this group.");
        }
        memberRepository.deleteByConversationConversationIdAndUserUserId(conversationId, memberUserId);
        return toConversationResponse(conversation, currentUserId, true);
    }

    @Override
    @Transactional
    public void leaveGroup(Long conversationId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        ChatConversation conversation = getConversation(conversationId);
        validateGroupConversation(conversation);

        if (conversation.getOwner() != null && conversation.getOwner().getUserId().equals(currentUserId)) {
            throw new AppException(ErrorCode.CHAT_MESSAGE_INVALID, "Group owner cannot leave the group. Delete the group instead.");
        }

        getConversationMember(conversationId, currentUserId);
        memberRepository.deleteByConversationConversationIdAndUserUserId(conversationId, currentUserId);
    }

    @Override
    @Transactional
    public void deleteGroup(Long conversationId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        ChatConversation conversation = getConversation(conversationId);
        validateGroupOwner(conversation, currentUserId, "Only group owner can delete this group.");
        conversationRepository.delete(conversation);
    }

    @Override
    @Transactional(readOnly = true)
    public ChatConversationResponse getConversationDetail(Long conversationId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        ChatConversation conversation = getConversation(conversationId);
        validateParticipant(conversation, currentUserId);
        return toConversationResponse(conversation, currentUserId, true);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ChatConversationResponse> getMyConversations(int page, int size) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Pageable pageable = createPageable(page, size);
        Page<ChatConversation> conversations = conversationRepository.findMyConversations(currentUserId, pageable);
        return PageResponse.<ChatConversationResponse>builder()
                .currentPage(conversations.getNumber())
                .pageSize(conversations.getSize())
                .totalElements(conversations.getTotalElements())
                .totalPages(conversations.getTotalPages())
                .data(conversations.map(conversation -> toConversationResponse(conversation, currentUserId)).getContent())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ChatMessageResponse> getConversationMessages(Long conversationId, int page, int size) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        validateParticipant(getConversation(conversationId), currentUserId);
        Page<ChatMessage> messages = messageRepository.findByConversationConversationIdOrderByCreatedAtDesc(
                conversationId,
                createPageable(page, size)
        );
        return PageResponse.<ChatMessageResponse>builder()
                .currentPage(messages.getNumber())
                .pageSize(messages.getSize())
                .totalElements(messages.getTotalElements())
                .totalPages(messages.getTotalPages())
                .data(messages.map(message -> chatMapper.toMessageResponse(message, currentUserId)).getContent())
                .build();
    }

    @Override
    @Transactional
    public ChatMessageResponse sendMessage(ChatMessageSendRequest request, Integer senderUserId) {
        validateMessageContent(request);

        ChatConversation conversation = resolveConversationForSend(request, senderUserId);
        validateParticipant(conversation, senderUserId);
        User sender = getUser(senderUserId);
        User receiver = isGroupConversation(conversation) ? null : resolveOtherParticipant(conversation, senderUserId);

        ChatMessage message = ChatMessage.builder()
                .conversation(conversation)
                .sender(sender)
                .receiver(receiver)
                .text(normalizeText(request.getText()))
                .imageUrl(normalizeText(request.getImageUrl()))
                .status(ChatMessageStatus.SENT)
                .build();
        ChatMessage savedMessage = messageRepository.saveAndFlush(message);

        conversation.setLastMessage(buildLastMessage(savedMessage));
        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        ChatMessageResponse receiverPayload = receiver == null
                ? null
                : chatMapper.toMessageResponse(savedMessage, receiver.getUserId());
        ChatMessageResponse senderPayload = chatMapper.toMessageResponse(savedMessage, senderUserId);
        Long conversationId = conversation.getConversationId();
        Integer receiverUserId = receiver == null ? null : receiver.getUserId();

        runAfterCommit(() -> {
            if (isGroupConversation(conversation)) {
                pushGroupMessage(conversationId, senderUserId, savedMessage);
            } else {
                pushMessage(receiverUserId, receiverPayload);
                pushMessage(senderUserId, senderPayload);
            }
            cancelTypingTimeout(conversationId, senderUserId);
            pushTyping(conversation, senderUserId, false);
        });
        log.info("Saved chat message id={} conversationId={} senderUserId={} receiverUserId={}",
                savedMessage.getMessageId(), conversationId, senderUserId, receiverUserId);
        return senderPayload;
    }

    @Override
    public void sendTyping(ChatTypingRequest request, Integer senderUserId) {
        ChatConversation conversation = getConversation(request.getConversationId());
        validateParticipant(conversation, senderUserId);
        pushTyping(conversation, senderUserId, request.isTyping());

        String key = typingKey(conversation.getConversationId(), senderUserId);
        cancelTypingTimeout(key);
        if (request.isTyping()) {
            typingTimeouts.put(key, chatTaskScheduler.schedule(
                    () -> pushTyping(conversation, senderUserId, false),
                    Instant.now().plus(TYPING_IDLE_TIMEOUT)
            ));
        }
    }

    @Override
    @Transactional
    public ChatStatusResponse markConversationAsRead(Long conversationId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        ChatConversation conversation = getConversation(conversationId);
        validateParticipant(conversation, currentUserId);
        LocalDateTime readAt = LocalDateTime.now();

        if (isGroupConversation(conversation)) {
            ChatConversationMember member = getConversationMember(conversationId, currentUserId);
            long unreadBeforeRead = countGroupUnreadMessages(conversationId, currentUserId, member.getLastReadAt());
            member.setLastReadAt(readAt);
            ChatStatusResponse response = ChatStatusResponse.builder()
                    .conversationId(conversationId)
                    .status(ChatMessageStatus.READ)
                    .readerId(currentUserId)
                    .updatedCount((int) unreadBeforeRead)
                    .readAt(readAt)
                    .build();
            runAfterCommit(() -> pushGroupStatus(conversationId, currentUserId, response));
            return response;
        }

        User senderToNotify = resolveOtherParticipant(conversation, currentUserId);
        int updatedCount = messageRepository.markConversationMessagesAsRead(conversationId, currentUserId, readAt);

        ChatStatusResponse response = ChatStatusResponse.builder()
                .conversationId(conversationId)
                .status(ChatMessageStatus.READ)
                .readerId(currentUserId)
                .updatedCount(updatedCount)
                .readAt(readAt)
                .build();
        if (updatedCount > 0) {
            runAfterCommit(() -> pushStatus(senderToNotify.getUserId(), response));
        }
        return response;
    }

    private ChatConversation resolveConversationForSend(ChatMessageSendRequest request, Integer senderUserId) {
        if (request.getConversationId() != null) {
            return getConversation(request.getConversationId());
        }
        if (request.getRecipientUserId() == null) {
            throw new AppException(ErrorCode.CHAT_MESSAGE_INVALID, "conversationId or recipientUserId is required.");
        }
        return getOrCreateConversation(senderUserId, request.getRecipientUserId());
    }

    private ChatConversation getOrCreateConversation(Integer currentUserId, Integer participantUserId) {
        if (participantUserId == null || currentUserId.equals(participantUserId)) {
            throw new AppException(ErrorCode.CHAT_MESSAGE_INVALID, "Invalid chat participant.");
        }

        int participantOneId = Math.min(currentUserId, participantUserId);
        int participantTwoId = Math.max(currentUserId, participantUserId);
        return conversationRepository.findByParticipantOneUserIdAndParticipantTwoUserId(participantOneId, participantTwoId)
                .orElseGet(() -> createConversationSafely(participantOneId, participantTwoId));
    }

    private ChatConversation createConversationSafely(Integer participantOneId, Integer participantTwoId) {
        User participantOne = getUser(participantOneId);
        User participantTwo = getUser(participantTwoId);
        try {
            return conversationRepository.saveAndFlush(ChatConversation.builder()
                    .type(ChatConversationType.DIRECT)
                    .participantOne(participantOne)
                    .participantTwo(participantTwo)
                    .build());
        } catch (DataIntegrityViolationException exception) {
            log.info("Conversation already exists after concurrent create participantOneId={} participantTwoId={}",
                    participantOneId, participantTwoId);
            return conversationRepository
                    .findByParticipantOneUserIdAndParticipantTwoUserId(participantOneId, participantTwoId)
                    .orElseThrow(() -> exception);
        }
    }

    private ChatConversation getConversation(Long conversationId) {
        if (conversationId == null) {
            throw new AppException(ErrorCode.CHAT_CONVERSATION_NOT_FOUND);
        }
        return conversationRepository.findByConversationId(conversationId)
                .orElseThrow(() -> new AppException(ErrorCode.CHAT_CONVERSATION_NOT_FOUND));
    }

    private User getUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    private ChatConversationResponse toConversationResponse(ChatConversation conversation, Integer currentUserId) {
        return toConversationResponse(conversation, currentUserId, false);
    }

    private ChatConversationResponse toConversationResponse(
            ChatConversation conversation,
            Integer currentUserId,
            boolean includeMembers
    ) {
        long unreadCount = isGroupConversation(conversation)
                ? countGroupUnreadMessages(
                        conversation.getConversationId(),
                        currentUserId,
                        memberRepository.findByConversationConversationIdAndUserUserId(
                                        conversation.getConversationId(),
                                        currentUserId
                                )
                                .map(ChatConversationMember::getLastReadAt)
                                .orElse(null)
                )
                : messageRepository.countByConversationConversationIdAndReceiverUserIdAndStatus(
                        conversation.getConversationId(),
                        currentUserId,
                        ChatMessageStatus.SENT
                );
        long memberCount = isGroupConversation(conversation)
                ? memberRepository.countByConversationConversationId(conversation.getConversationId())
                : 2;
        List<ChatConversationMemberResponse> members = includeMembers
                ? memberRepository.findByConversationConversationIdOrderByCreatedAtAsc(conversation.getConversationId())
                .stream()
                .map(chatMapper::toMemberResponse)
                .toList()
                : null;
        return chatMapper.toConversationResponse(conversation, currentUserId, unreadCount, memberCount, members);
    }

    private void validateParticipant(ChatConversation conversation, Integer userId) {
        if (!isParticipant(conversation, userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "You are not a participant of this conversation.");
        }
    }

    private boolean isParticipant(ChatConversation conversation, Integer userId) {
        if (isGroupConversation(conversation)) {
            return memberRepository.existsByConversationConversationIdAndUserUserId(
                    conversation.getConversationId(),
                    userId
            );
        }
        return conversation.getParticipantOne().getUserId().equals(userId)
                || conversation.getParticipantTwo().getUserId().equals(userId);
    }

    private User resolveOtherParticipant(ChatConversation conversation, Integer userId) {
        return conversation.getParticipantOne().getUserId().equals(userId)
                ? conversation.getParticipantTwo()
                : conversation.getParticipantOne();
    }

    private ChatConversationMember getConversationMember(Long conversationId, Integer userId) {
        return memberRepository.findByConversationConversationIdAndUserUserId(conversationId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED, "You are not a member of this group."));
    }

    private void validateGroupConversation(ChatConversation conversation) {
        if (!isGroupConversation(conversation)) {
            throw new AppException(ErrorCode.CHAT_MESSAGE_INVALID, "Conversation is not a group.");
        }
    }

    private void validateGroupOwner(ChatConversation conversation, Integer userId, String message) {
        validateGroupConversation(conversation);
        if (conversation.getOwner() == null || !conversation.getOwner().getUserId().equals(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED, message);
        }
    }

    private boolean isGroupConversation(ChatConversation conversation) {
        return conversation.getType() == ChatConversationType.GROUP;
    }

    private void validateMessageContent(ChatMessageSendRequest request) {
        if (request == null
                || (!StringUtils.hasText(request.getText()) && !StringUtils.hasText(request.getImageUrl()))) {
            throw new AppException(ErrorCode.CHAT_MESSAGE_INVALID, "Message text or imageUrl is required.");
        }
    }

    private String buildLastMessage(ChatMessage message) {
        if (StringUtils.hasText(message.getText())) {
            return message.getText();
        }
        return "[Image]";
    }

    private String normalizeText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String normalizeRequiredText(String value, String message) {
        String normalized = normalizeText(value);
        if (!StringUtils.hasText(normalized)) {
            throw new AppException(ErrorCode.CHAT_MESSAGE_INVALID, message);
        }
        return normalized;
    }

    private Set<Integer> normalizeMemberUserIds(List<Integer> memberUserIds, Integer currentUserId) {
        Set<Integer> ids = new LinkedHashSet<>();
        if (memberUserIds != null) {
            memberUserIds.stream()
                    .filter(id -> id != null && !id.equals(currentUserId))
                    .forEach(ids::add);
        }
        if (ids.isEmpty()) {
            throw new AppException(ErrorCode.CHAT_MESSAGE_INVALID, "Group must have at least one member besides owner.");
        }
        return ids;
    }

    private void pushTyping(ChatConversation conversation, Integer senderUserId, boolean typing) {
        if (isGroupConversation(conversation)) {
            memberRepository.findMemberUserIds(conversation.getConversationId()).stream()
                    .filter(userId -> !userId.equals(senderUserId))
                    .forEach(receiverUserId -> pushTyping(
                            conversation.getConversationId(),
                            senderUserId,
                            receiverUserId,
                            typing
                    ));
            return;
        }
        User receiver = resolveOtherParticipant(conversation, senderUserId);
        pushTyping(conversation.getConversationId(), senderUserId, receiver.getUserId(), typing);
    }

    private void pushTyping(Long conversationId, Integer senderUserId, Integer receiverUserId, boolean typing) {
        messagingTemplate.convertAndSendToUser(
                String.valueOf(receiverUserId),
                CHAT_TYPING_DESTINATION,
                ChatTypingResponse.builder()
                        .conversationId(conversationId)
                        .senderId(senderUserId)
                        .typing(typing)
                        .build()
        );
    }

    private void pushMessage(Integer receiverUserId, ChatMessageResponse payload) {
        messagingTemplate.convertAndSendToUser(
                String.valueOf(receiverUserId),
                CHAT_MESSAGE_DESTINATION,
                payload
        );
        log.info("Pushed chat message id={} conversationId={} receiverUserId={} destination={}",
                payload.getMessageId(), payload.getConversationId(), receiverUserId, CHAT_MESSAGE_DESTINATION);
    }

    private void pushGroupMessage(Long conversationId, Integer senderUserId, ChatMessage savedMessage) {
        memberRepository.findMemberUserIds(conversationId).stream()
                .forEach(memberUserId -> pushMessage(
                        memberUserId,
                        chatMapper.toMessageResponse(savedMessage, memberUserId)
                ));
    }

    private void pushStatus(Integer receiverUserId, ChatStatusResponse payload) {
        messagingTemplate.convertAndSendToUser(
                String.valueOf(receiverUserId),
                CHAT_STATUS_DESTINATION,
                payload
        );
        log.info("Pushed chat status conversationId={} receiverUserId={} destination={} updatedCount={}",
                payload.getConversationId(), receiverUserId, CHAT_STATUS_DESTINATION, payload.getUpdatedCount());
    }

    private void pushGroupStatus(Long conversationId, Integer readerUserId, ChatStatusResponse payload) {
        memberRepository.findMemberUserIds(conversationId).stream()
                .filter(memberUserId -> !memberUserId.equals(readerUserId))
                .forEach(memberUserId -> pushStatus(memberUserId, payload));
    }

    private long countGroupUnreadMessages(Long conversationId, Integer userId, LocalDateTime lastReadAt) {
        if (lastReadAt == null) {
            return messageRepository.countGroupUnreadMessages(conversationId, userId);
        }
        return messageRepository.countGroupUnreadMessagesAfter(conversationId, userId, lastReadAt);
    }

    private void runAfterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            action.run();
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                action.run();
            }
        });
    }

    private void cancelTypingTimeout(Long conversationId, Integer senderUserId) {
        cancelTypingTimeout(typingKey(conversationId, senderUserId));
    }

    private void cancelTypingTimeout(String key) {
        ScheduledFuture<?> future = typingTimeouts.remove(key);
        if (future != null) {
            future.cancel(false);
        }
    }

    private String typingKey(Long conversationId, Integer senderUserId) {
        return conversationId + ":" + senderUserId;
    }

    private Pageable createPageable(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }
}
