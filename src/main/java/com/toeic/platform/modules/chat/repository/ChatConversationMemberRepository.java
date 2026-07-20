package com.toeic.platform.modules.chat.repository;

import com.toeic.platform.modules.chat.entity.ChatConversationMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatConversationMemberRepository extends JpaRepository<ChatConversationMember, Long> {

    @EntityGraph(attributePaths = {"conversation", "user"})
    Optional<ChatConversationMember> findByConversationConversationIdAndUserUserId(Long conversationId, Integer userId);

    boolean existsByConversationConversationIdAndUserUserId(Long conversationId, Integer userId);

    @EntityGraph(attributePaths = {"user"})
    List<ChatConversationMember> findByConversationConversationIdOrderByCreatedAtAsc(Long conversationId);

    long countByConversationConversationId(Long conversationId);

    @Query("""
            select member.user.userId
            from ChatConversationMember member
            where member.conversation.conversationId = :conversationId
            """)
    List<Integer> findMemberUserIds(@Param("conversationId") Long conversationId);

    @Modifying
    void deleteByConversationConversationIdAndUserUserId(Long conversationId, Integer userId);
}
