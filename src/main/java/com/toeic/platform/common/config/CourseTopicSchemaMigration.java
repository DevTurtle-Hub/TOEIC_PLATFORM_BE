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
public class CourseTopicSchemaMigration {

    private final JdbcTemplate jdbcTemplate;

    @Bean
    public CommandLineRunner migrateCourseTopicSchema() {
        return args -> {
            migrateCourseEnumValues();

            if (!tableExists("course_topics")) {
                return;
            }

            jdbcTemplate.execute("ALTER TABLE course_topics ADD COLUMN IF NOT EXISTS topic_type varchar(30)");

            if (columnExists("course_topics", "content_type")) {
                jdbcTemplate.update("""
                        UPDATE course_topics
                        SET topic_type = content_type
                        WHERE topic_type IS NULL
                          AND content_type IS NOT NULL
                        """);
            }

            if (tableExists("learning_modules") && columnExists("learning_modules", "content_type")) {
                jdbcTemplate.update("""
                        UPDATE course_topics topic
                        SET topic_type = module.content_type
                        FROM learning_modules module
                        WHERE topic.module_id = module.module_id
                          AND topic.topic_type IS NULL
                          AND module.content_type IS NOT NULL
                        """);
            }

            migrateLegacyTopicJson();

            jdbcTemplate.execute("ALTER TABLE course_topics DROP COLUMN IF EXISTS data_json");
            jdbcTemplate.execute("ALTER TABLE course_topics DROP COLUMN IF EXISTS metadata_json");
            jdbcTemplate.execute("ALTER TABLE course_topics DROP COLUMN IF EXISTS content_type");
            if (tableExists("learning_modules")) {
                jdbcTemplate.execute("ALTER TABLE learning_modules DROP COLUMN IF EXISTS content_type");
            }

            log.info("Course topic schema migration completed: learning_modules has no content_type, course_topics uses topic_type.");
        };
    }

    private void migrateCourseEnumValues() {
        migrateCourseStatuses();
        migrateCourseTypes();
        migrateCourseContentTypes();
        migrateCourseTags();
        migrateTopicTypes();
        migrateLessonDataTypes();
        dropEnrollmentStatusColumn();
    }

    private void migrateCourseStatuses() {
        if (!tableExists("courses") || !columnExists("courses", "status")) {
            return;
        }

        jdbcTemplate.execute("""
                DO $$
                DECLARE
                    constraint_name text;
                BEGIN
                    FOR constraint_name IN
                        SELECT conname
                        FROM pg_constraint
                        WHERE conrelid = 'courses'::regclass
                          AND contype = 'c'
                          AND pg_get_constraintdef(oid) ILIKE '%status%'
                    LOOP
                        EXECUTE format('ALTER TABLE courses DROP CONSTRAINT IF EXISTS %I', constraint_name);
                    END LOOP;
                END $$;
                """);

        jdbcTemplate.update("""
                UPDATE courses
                SET status = CASE
                    WHEN UPPER(status) IN ('ACTIVE', 'PUBLISHED', 'PUBLIC') THEN 'ACTIVE'
                    WHEN UPPER(status) IN ('DRAFT', 'PRIVATE') THEN 'DRAFT'
                    WHEN UPPER(status) IN ('PENDING', 'PENDING_REVIEW', 'REJECTED') THEN 'PENDING_REVIEW'
                    WHEN status IS NULL THEN 'ACTIVE'
                    ELSE 'ACTIVE'
                END
                """);

        jdbcTemplate.execute("""
                ALTER TABLE courses
                ADD CONSTRAINT courses_status_check
                CHECK (status IN ('DRAFT', 'PENDING_REVIEW', 'ACTIVE'))
                """);
    }

    private void migrateCourseTypes() {
        if (!tableExists("courses") || !columnExists("courses", "course_type")) {
            return;
        }

        jdbcTemplate.update("""
                UPDATE courses
                SET course_type = CASE
                    WHEN UPPER(course_type) IN ('FREE_CONTENT', 'FREE', 'FREE_COURSE') THEN 'FREE_CONTENT'
                    WHEN UPPER(course_type) IN ('PAID_SCHEDULED', 'PAID', 'SCHEDULED', 'PAID_COURSE') THEN 'PAID_SCHEDULED'
                    WHEN course_type IS NULL THEN 'FREE_CONTENT'
                    ELSE 'FREE_CONTENT'
                END
                """);
    }

    private void migrateCourseContentTypes() {
        if (!tableExists("courses") || !columnExists("courses", "content_type")) {
            return;
        }

        jdbcTemplate.update("""
                UPDATE courses
                SET content_type = CASE
                    WHEN UPPER(content_type) IN ('VOCABULARY', 'GRAMMAR', 'LISTENING', 'READING', 'FULL_SKILL') THEN UPPER(content_type)
                    WHEN UPPER(content_type) IN ('FULLSKILL', 'FULL_SKILLS', 'ALL', 'MIXED') THEN 'FULL_SKILL'
                    WHEN content_type IS NULL THEN 'FULL_SKILL'
                    ELSE 'FULL_SKILL'
                END
                """);
    }

    private void migrateCourseTags() {
        if (!tableExists("course_tags") || !columnExists("course_tags", "tag")) {
            return;
        }

        jdbcTemplate.update("""
                UPDATE course_tags
                SET tag = CASE
                    WHEN UPPER(tag) IN ('HOT', 'FREE', 'POPULAR', 'BEST_SELLER') THEN UPPER(tag)
                    WHEN UPPER(tag) IN ('BESTSELLER', 'BEST-SELLER', 'BEST SELLER') THEN 'BEST_SELLER'
                    ELSE NULL
                END
                """);
        jdbcTemplate.update("DELETE FROM course_tags WHERE tag IS NULL");
    }

    private void migrateTopicTypes() {
        if (!tableExists("course_topics") || !columnExists("course_topics", "topic_type")) {
            return;
        }

        jdbcTemplate.update("""
                UPDATE course_topics
                SET topic_type = CASE
                    WHEN UPPER(topic_type) IN ('VOCABULARY', 'GRAMMAR', 'READING', 'LISTENING') THEN UPPER(topic_type)
                    WHEN UPPER(topic_type) LIKE 'READING%' THEN 'READING'
                    WHEN UPPER(topic_type) LIKE 'LISTENING%' THEN 'LISTENING'
                    WHEN UPPER(topic_type) LIKE 'GRAMMAR%' THEN 'GRAMMAR'
                    WHEN UPPER(topic_type) LIKE 'VOCAB%' THEN 'VOCABULARY'
                    ELSE NULL
                END
                WHERE topic_type IS NOT NULL
                """);
    }

    private void migrateLessonDataTypes() {
        if (!tableExists("course_lesson_data") || !columnExists("course_lesson_data", "content_type")) {
            return;
        }

        jdbcTemplate.update("""
                UPDATE course_lesson_data
                SET content_type = CASE
                    WHEN UPPER(content_type) IN ('VOCABULARY', 'GRAMMAR', 'READING', 'LISTENING') THEN UPPER(content_type)
                    WHEN UPPER(content_type) LIKE 'READING%' THEN 'READING'
                    WHEN UPPER(content_type) LIKE 'LISTENING%' THEN 'LISTENING'
                    WHEN UPPER(content_type) LIKE 'GRAMMAR%' THEN 'GRAMMAR'
                    WHEN UPPER(content_type) LIKE 'VOCAB%' THEN 'VOCABULARY'
                    WHEN content_type IS NULL THEN 'VOCABULARY'
                    ELSE 'VOCABULARY'
                END
                """);
    }

    private void dropEnrollmentStatusColumn() {
        if (!tableExists("course_enrollments")) {
            return;
        }

        jdbcTemplate.execute("ALTER TABLE course_enrollments DROP COLUMN IF EXISTS status");
    }

    private void migrateLegacyTopicJson() {
        if (!tableExists("course_lesson_data") || !columnExists("course_topics", "data_json")) {
            return;
        }

        boolean hasTopicContentType = columnExists("course_topics", "content_type");
        boolean hasModuleContentType = tableExists("learning_modules") && columnExists("learning_modules", "content_type");
        boolean hasMetadataJson = columnExists("course_topics", "metadata_json");
        String contentTypeExpression = resolveContentTypeExpression(hasTopicContentType, hasModuleContentType);
        String metadataExpression = hasMetadataJson ? "topic.metadata_json" : "NULL";

        jdbcTemplate.update("""
                INSERT INTO course_lesson_data (
                    created_at,
                    created_by,
                    updated_at,
                    updated_by,
                    topic_id,
                    content_type,
                    data_json,
                    metadata_json
                )
                SELECT
                    COALESCE(topic.created_at, CURRENT_TIMESTAMP),
                    COALESCE(topic.created_by, 'system'),
                    COALESCE(topic.updated_at, CURRENT_TIMESTAMP),
                    COALESCE(topic.updated_by, 'system'),
                    topic.topic_id,
                    %s,
                    CASE
                        WHEN topic.data_json IS NULL OR btrim(topic.data_json) = '' THEN '[]'
                        ELSE topic.data_json
                    END,
                    %s
                FROM course_topics topic
                LEFT JOIN learning_modules module ON module.module_id = topic.module_id
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM course_lesson_data lesson_data
                    WHERE lesson_data.topic_id = topic.topic_id
                )
                """.formatted(contentTypeExpression, metadataExpression));
    }

    private String resolveContentTypeExpression(boolean hasTopicContentType, boolean hasModuleContentType) {
        if (hasTopicContentType && hasModuleContentType) {
            return "COALESCE(topic.topic_type, topic.content_type, module.content_type, 'VOCABULARY')";
        }
        if (hasTopicContentType) {
            return "COALESCE(topic.topic_type, topic.content_type, 'VOCABULARY')";
        }
        if (hasModuleContentType) {
            return "COALESCE(topic.topic_type, module.content_type, 'VOCABULARY')";
        }
        return "COALESCE(topic.topic_type, 'VOCABULARY')";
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

    private boolean columnExists(String tableName, String columnName) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.columns
                WHERE table_schema = current_schema()
                  AND table_name = ?
                  AND column_name = ?
                """, Integer.class, tableName, columnName);
        return count != null && count > 0;
    }
}
