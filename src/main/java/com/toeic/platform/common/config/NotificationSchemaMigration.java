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
public class NotificationSchemaMigration {

    private final JdbcTemplate jdbcTemplate;

    @Bean
    public CommandLineRunner migrateNotificationSchema() {
        return args -> {
            jdbcTemplate.execute("""
                    ALTER TABLE notifications
                    DROP CONSTRAINT IF EXISTS notifications_type_check
                    """);
            jdbcTemplate.execute("""
                    ALTER TABLE notifications
                    ADD CONSTRAINT notifications_type_check
                    CHECK (type IN (
                        'PROFILE_UPDATED',
                        'FREE_COURSE_ENROLLED',
                        'PAID_COURSE_PURCHASED',
                        'COURSE_CREATED',
                        'COURSE_UPDATED',
                        'COURSE_DELETED',
                        'STUDENT_ENROLLED',
                        'EXAM_SUBMITTED',
                        'EXAM_EXPIRED',
                        'EXAM_ATTEMPT_LIMIT_REACHED',
                        'FRIEND_REQUEST_RECEIVED',
                        'FRIEND_REQUEST_ACCEPTED',
                        'FRIEND_REQUEST_REJECTED'
                    ))
                    """);
            log.info("Notification schema migration completed.");
        };
    }
}
