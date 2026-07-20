package com.toeic.platform.modules.chat.repository;

import com.toeic.platform.modules.chat.entity.ChatConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatConversationRepository extends JpaRepository<ChatConversation, Long> {

    @EntityGraph(attributePaths = {"participantOne", "participantTwo", "owner"})
    Optional<ChatConversation> findByConversationId(Long conversationId);

    @EntityGraph(attributePaths = {"participantOne", "participantTwo", "owner"})
    Optional<ChatConversation> findByParticipantOneUserIdAndParticipantTwoUserId(
            Integer participantOneUserId,
            Integer participantTwoUserId
    );

    @EntityGraph(attributePaths = {"participantOne", "participantTwo", "owner"})
    @Query("""
            select conversation
            from ChatConversation conversation
            where (conversation.type = com.toeic.platform.modules.chat.enumeration.ChatConversationType.DIRECT
                   and (conversation.participantOne.userId = :userId
                        or conversation.participantTwo.userId = :userId))
               or exists (
                    select member.memberId
                    from ChatConversationMember member
                    where member.conversation = conversation
                      and member.user.userId = :userId
               )
            order by conversation.lastMessageAt desc, conversation.updatedAt desc
            """)
    Page<ChatConversation> findMyConversations(@Param("userId") Integer userId, Pageable pageable);
}
