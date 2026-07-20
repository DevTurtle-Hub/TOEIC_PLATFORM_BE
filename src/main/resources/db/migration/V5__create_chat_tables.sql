CREATE TABLE IF NOT EXISTS chat_conversations (
    conversation_id BIGSERIAL PRIMARY KEY,
    participant_one_user_id INTEGER NOT NULL,
    participant_two_user_id INTEGER NOT NULL,
    last_message TEXT,
    last_message_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
    updated_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
    CONSTRAINT fk_chat_conversations_participant_one
        FOREIGN KEY (participant_one_user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_chat_conversations_participant_two
        FOREIGN KEY (participant_two_user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_chat_conversations_distinct_participants
        CHECK (participant_one_user_id <> participant_two_user_id),
    CONSTRAINT uk_chat_conversations_participants
        UNIQUE (participant_one_user_id, participant_two_user_id)
);

CREATE TABLE IF NOT EXISTS chat_messages (
    message_id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    sender_user_id INTEGER NOT NULL,
    receiver_user_id INTEGER NOT NULL,
    message_text TEXT,
    image_url VARCHAR(1000),
    status VARCHAR(20) NOT NULL DEFAULT 'SENT',
    read_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
    updated_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
    CONSTRAINT fk_chat_messages_conversation
        FOREIGN KEY (conversation_id) REFERENCES chat_conversations(conversation_id) ON DELETE CASCADE,
    CONSTRAINT fk_chat_messages_sender
        FOREIGN KEY (sender_user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_chat_messages_receiver
        FOREIGN KEY (receiver_user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_chat_messages_status
        CHECK (status IN ('SENT', 'READ')),
    CONSTRAINT chk_chat_messages_content
        CHECK (message_text IS NOT NULL OR image_url IS NOT NULL)
);

CREATE INDEX IF NOT EXISTS idx_chat_conversations_participant_one
    ON chat_conversations (participant_one_user_id, last_message_at DESC);

CREATE INDEX IF NOT EXISTS idx_chat_conversations_participant_two
    ON chat_conversations (participant_two_user_id, last_message_at DESC);

CREATE INDEX IF NOT EXISTS idx_chat_messages_conversation_created
    ON chat_messages (conversation_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_chat_messages_receiver_status
    ON chat_messages (receiver_user_id, status);
