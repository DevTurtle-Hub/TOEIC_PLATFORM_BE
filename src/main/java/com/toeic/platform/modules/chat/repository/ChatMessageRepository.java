package com.toeic.platform.modules.chat.repository;

import com.toeic.platform.modules.chat.entity.ChatMessage;
import com.toeic.platform.modules.chat.enumeration.ChatMessageStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @EntityGraph(attributePaths = {"sender", "receiver", "conversation"})
    Page<ChatMessage> findByConversationConversationIdOrderByCreatedAtDesc(Long conversationId, Pageable pageable);

    long countByConversationConversationIdAndReceiverUserIdAndStatus(
            Long conversationId,
            Integer receiverUserId,
            ChatMessageStatus status
    );

    @Query("""
            select count(message)
            from ChatMessage message
            where message.conversation.conversationId = :conversationId
              and message.sender.userId <> :userId
            """)
    long countGroupUnreadMessages(
            @Param("conversationId") Long conversationId,
            @Param("userId") Integer userId
    );

    @Query("""
            select count(message)
            from ChatMessage message
            where message.conversation.conversationId = :conversationId
              and message.sender.userId <> :userId
              and message.createdAt > :lastReadAt
            """)
    long countGroupUnreadMessagesAfter(
            @Param("conversationId") Long conversationId,
            @Param("userId") Integer userId,
            @Param("lastReadAt") LocalDateTime lastReadAt
    );

    @Modifying
    @Query("""
            update ChatMessage message
            set message.status = com.toeic.platform.modules.chat.enumeration.ChatMessageStatus.READ,
                message.readAt = :readAt
            where message.conversation.conversationId = :conversationId
              and message.receiver.userId = :readerId
              and message.status <> com.toeic.platform.modules.chat.enumeration.ChatMessageStatus.READ
            """)
    int markConversationMessagesAsRead(
            @Param("conversationId") Long conversationId,
            @Param("readerId") Integer readerId,
            @Param("readAt") LocalDateTime readAt
    );
}
