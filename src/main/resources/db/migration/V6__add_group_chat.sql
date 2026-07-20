ALTER TABLE chat_conversations
    ADD COLUMN IF NOT EXISTS conversation_type VARCHAR(20) NOT NULL DEFAULT 'DIRECT',
    ADD COLUMN IF NOT EXISTS group_name VARCHAR(150),
    ADD COLUMN IF NOT EXISTS group_avatar_url VARCHAR(1000),
    ADD COLUMN IF NOT EXISTS owner_user_id INTEGER;

ALTER TABLE chat_conversations
    ALTER COLUMN participant_one_user_id DROP NOT NULL,
    ALTER COLUMN participant_two_user_id DROP NOT NULL;

ALTER TABLE chat_messages
    ALTER COLUMN receiver_user_id DROP NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'fk_chat_conversations_owner'
    ) THEN
        ALTER TABLE chat_conversations
            ADD CONSTRAINT fk_chat_conversations_owner
            FOREIGN KEY (owner_user_id) REFERENCES users(user_id) ON DELETE SET NULL;
    END IF;
END $$;

ALTER TABLE chat_conversations
    DROP CONSTRAINT IF EXISTS chk_chat_conversations_distinct_participants;

ALTER TABLE chat_conversations
    DROP CONSTRAINT IF EXISTS chk_chat_conversations_type;

ALTER TABLE chat_conversations
    ADD CONSTRAINT chk_chat_conversations_type
    CHECK (
        (
            conversation_type = 'DIRECT'
            AND participant_one_user_id IS NOT NULL
            AND participant_two_user_id IS NOT NULL
            AND participant_one_user_id <> participant_two_user_id
        )
        OR
        (
            conversation_type = 'GROUP'
            AND group_name IS NOT NULL
        )
    );

CREATE TABLE IF NOT EXISTS chat_conversation_members (
    member_id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    user_id INTEGER NOT NULL,
    member_role VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    last_read_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
    updated_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
    CONSTRAINT fk_chat_conversation_members_conversation
        FOREIGN KEY (conversation_id) REFERENCES chat_conversations(conversation_id) ON DELETE CASCADE,
    CONSTRAINT fk_chat_conversation_members_user
        FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT uk_chat_conversation_members_conversation_user
        UNIQUE (conversation_id, user_id),
    CONSTRAINT chk_chat_conversation_members_role
        CHECK (member_role IN ('OWNER', 'MEMBER'))
);

INSERT INTO chat_conversation_members (conversation_id, user_id, member_role, created_at, updated_at, created_by, updated_by)
SELECT conversation_id, participant_one_user_id, 'MEMBER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM'
FROM chat_conversations
WHERE conversation_type = 'DIRECT'
  AND participant_one_user_id IS NOT NULL
ON CONFLICT (conversation_id, user_id) DO NOTHING;

INSERT INTO chat_conversation_members (conversation_id, user_id, member_role, created_at, updated_at, created_by, updated_by)
SELECT conversation_id, participant_two_user_id, 'MEMBER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM'
FROM chat_conversations
WHERE conversation_type = 'DIRECT'
  AND participant_two_user_id IS NOT NULL
ON CONFLICT (conversation_id, user_id) DO NOTHING;

CREATE INDEX IF NOT EXISTS idx_chat_conversation_members_user
    ON chat_conversation_members (user_id, conversation_id);

CREATE INDEX IF NOT EXISTS idx_chat_conversation_members_conversation
    ON chat_conversation_members (conversation_id);
