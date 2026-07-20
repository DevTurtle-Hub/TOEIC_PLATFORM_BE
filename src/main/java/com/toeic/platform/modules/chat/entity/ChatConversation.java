package com.toeic.platform.modules.chat.entity;

import com.toeic.platform.common.entity.BaseEntity;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.chat.enumeration.ChatConversationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_conversations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatConversation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "conversation_id")
    private Long conversationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_one_user_id")
    private User participantOne;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_two_user_id")
    private User participantTwo;

    @Enumerated(EnumType.STRING)
    @Column(name = "conversation_type", length = 20)
    @Builder.Default
    private ChatConversationType type = ChatConversationType.DIRECT;

    @Column(name = "group_name", length = 150)
    private String groupName;

    @Column(name = "group_avatar_url", length = 1000)
    private String groupAvatarUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_user_id")
    private User owner;

    @Column(name = "last_message", columnDefinition = "TEXT")
    private String lastMessage;

    @Column(name = "last_message_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private LocalDateTime lastMessageAt;
}
