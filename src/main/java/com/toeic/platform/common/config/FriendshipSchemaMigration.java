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
public class FriendshipSchemaMigration {

    private final JdbcTemplate jdbcTemplate;

    @Bean
    public CommandLineRunner migrateFriendshipSchema() {
        return args -> {
            jdbcTemplate.execute("""
                    CREATE TABLE IF NOT EXISTS friendships (
                        friendship_id BIGSERIAL PRIMARY KEY,
                        requester_user_id INTEGER NOT NULL,
                        addressee_user_id INTEGER NOT NULL,
                        user_one_id INTEGER NOT NULL,
                        user_two_id INTEGER NOT NULL,
                        status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                        responded_at TIMESTAMP WITH TIME ZONE,
                        created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        created_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
                        updated_by VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
                        CONSTRAINT fk_friendships_requester
                            FOREIGN KEY (requester_user_id) REFERENCES users(user_id) ON DELETE CASCADE,
                        CONSTRAINT fk_friendships_addressee
                            FOREIGN KEY (addressee_user_id) REFERENCES users(user_id) ON DELETE CASCADE,
                        CONSTRAINT fk_friendships_user_one
                            FOREIGN KEY (user_one_id) REFERENCES users(user_id) ON DELETE CASCADE,
                        CONSTRAINT fk_friendships_user_two
                            FOREIGN KEY (user_two_id) REFERENCES users(user_id) ON DELETE CASCADE,
                        CONSTRAINT uk_friendships_pair UNIQUE (user_one_id, user_two_id),
                        CONSTRAINT chk_friendships_distinct_users CHECK (user_one_id <> user_two_id),
                        CONSTRAINT chk_friendships_ordered_users CHECK (user_one_id < user_two_id),
                        CONSTRAINT chk_friendships_status CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED'))
                    )
                    """);
            jdbcTemplate.execute("""
                    CREATE INDEX IF NOT EXISTS idx_friendships_requester_status
                    ON friendships (requester_user_id, status, created_at DESC)
                    """);
            jdbcTemplate.execute("""
                    CREATE INDEX IF NOT EXISTS idx_friendships_addressee_status
                    ON friendships (addressee_user_id, status, created_at DESC)
                    """);
            jdbcTemplate.execute("""
                    CREATE INDEX IF NOT EXISTS idx_friendships_user_one_status
                    ON friendships (user_one_id, status)
                    """);
            jdbcTemplate.execute("""
                    CREATE INDEX IF NOT EXISTS idx_friendships_user_two_status
                    ON friendships (user_two_id, status)
                    """);
            log.info("Friendship schema migration completed.");
        };
    }
}
