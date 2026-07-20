package com.toeic.platform.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class ChatSchemaMigration {

    private final JdbcTemplate jdbcTemplate;

    @Bean
    public CommandLineRunner migrateChatSchema() {
        return args -> {
            if (!tableExists("chat_conversations")) {
                return;
            }

            jdbcTemplate.execute("ALTER TABLE chat_conversations ADD COLUMN IF NOT EXISTS conversation_type varchar(20)");
            jdbcTemplate.execute("ALTER TABLE chat_conversations ADD COLUMN IF NOT EXISTS group_name varchar(150)");
            jdbcTemplate.execute("ALTER TABLE chat_conversations ADD COLUMN IF NOT EXISTS group_avatar_url varchar(1000)");
            jdbcTemplate.execute("ALTER TABLE chat_conversations ADD COLUMN IF NOT EXISTS owner_user_id integer");
            jdbcTemplate.update("UPDATE chat_conversations SET conversation_type = 'DIRECT' WHERE conversation_type IS NULL");

            jdbcTemplate.execute("ALTER TABLE chat_conversations ALTER COLUMN participant_one_user_id DROP NOT NULL");
            jdbcTemplate.execute("ALTER TABLE chat_conversations ALTER COLUMN participant_two_user_id DROP NOT NULL");
            jdbcTemplate.execute("ALTER TABLE chat_conversations ALTER COLUMN conversation_type SET DEFAULT 'DIRECT'");
            jdbcTemplate.execute("ALTER TABLE chat_conversations ALTER COLUMN conversation_type SET NOT NULL");

            if (tableExists("chat_messages")) {
                jdbcTemplate.execute("ALTER TABLE chat_messages ALTER COLUMN receiver_user_id DROP NOT NULL");
            }

            addOwnerForeignKey();
            rebuildConversationTypeConstraint();
            createMemberTable();
            seedDirectConversationMembers();

            log.info("Chat schema migration completed: direct and group conversations are supported.");
        };
    }

    private void addOwnerForeignKey() {
        if (constraintExists("fk_chat_conversations_owner")) {
            return;
        }
        jdbcTemplate.execute("""
                ALTER TABLE chat_conversations
                ADD CONSTRAINT fk_chat_conversations_owner
                FOREIGN KEY (owner_user_id) REFERENCES users(user_id) ON DELETE SET NULL
                """);
    }

    private void rebuildConversationTypeConstraint() {
        jdbcTemplate.execute("ALTER TABLE chat_conversations DROP CONSTRAINT IF EXISTS chk_chat_conversations_distinct_participants");
        jdbcTemplate.execute("ALTER TABLE chat_conversations DROP CONSTRAINT IF EXISTS chk_chat_conversations_type");
        jdbcTemplate.execute("""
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
                )
                """);
    }

    private void createMemberTable() {
        jdbcTemplate.execute("""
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
                )
                """);
        jdbcTemplate.execute("""
                CREATE INDEX IF NOT EXISTS idx_chat_conversation_members_user
                ON chat_conversation_members (user_id, conversation_id)
                """);
        jdbcTemplate.execute("""
                CREATE INDEX IF NOT EXISTS idx_chat_conversation_members_conversation
                ON chat_conversation_members (conversation_id)
                """);
    }

    private void seedDirectConversationMembers() {
        jdbcTemplate.update("""
                INSERT INTO chat_conversation_members (
                    conversation_id,
                    user_id,
                    member_role,
                    created_at,
                    updated_at,
                    created_by,
                    updated_by
                )
                SELECT conversation_id, participant_one_user_id, 'MEMBER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM'
                FROM chat_conversations
                WHERE conversation_type = 'DIRECT'
                  AND participant_one_user_id IS NOT NULL
                ON CONFLICT (conversation_id, user_id) DO NOTHING
                """);
        jdbcTemplate.update("""
                INSERT INTO chat_conversation_members (
                    conversation_id,
                    user_id,
                    member_role,
                    created_at,
                    updated_at,
                    created_by,
                    updated_by
                )
                SELECT conversation_id, participant_two_user_id, 'MEMBER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM'
                FROM chat_conversations
                WHERE conversation_type = 'DIRECT'
                  AND participant_two_user_id IS NOT NULL
                ON CONFLICT (conversation_id, user_id) DO NOTHING
                """);
    }

    private boolean tableExists(String tableName) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = current_schema()
                  AND table_name = ?
                """, Integer.class, tableName);
        return count != null && count > 0;
    }

    private boolean constraintExists(String constraintName) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.table_constraints
                WHERE constraint_schema = current_schema()
                  AND constraint_name = ?
                """, Integer.class, constraintName);
        return count != null && count > 0;
    }
}
