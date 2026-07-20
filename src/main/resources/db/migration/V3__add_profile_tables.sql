-- =============================================================================
-- V3 - Profile module schema
-- =============================================================================

CREATE TABLE IF NOT EXISTS user_profiles (
    user_id INTEGER PRIMARY KEY REFERENCES users(user_id),
    hobbies VARCHAR(255),
    bio TEXT,
    address VARCHAR(255),
    school VARCHAR(255),
    avatar_url VARCHAR(500),
    cover_url VARCHAR(500),
    social_link VARCHAR(500),
    target_score INTEGER,
    base_level VARCHAR(100),
    exam_date DATE,
    priority_listening BOOLEAN NOT NULL DEFAULT FALSE,
    priority_reading BOOLEAN NOT NULL DEFAULT FALSE,
    priority_grammar BOOLEAN NOT NULL DEFAULT FALSE,
    notify_study_daily BOOLEAN NOT NULL DEFAULT FALSE,
    notify_new_courses BOOLEAN NOT NULL DEFAULT FALSE,
    settings TEXT DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NOT NULL DEFAULT 'system',
    updated_by VARCHAR(50) NOT NULL DEFAULT 'system'
);

ALTER TABLE teachers ADD COLUMN IF NOT EXISTS avatar VARCHAR(500);
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS cover_url VARCHAR(500);
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS gender VARCHAR(20);
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS address VARCHAR(255);
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS degree VARCHAR(255);
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS major VARCHAR(255);
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS university VARCHAR(255);
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS experience_years INTEGER;
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS rating NUMERIC(3, 2);
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS total_students INTEGER;
ALTER TABLE teachers ALTER COLUMN certificate_url DROP NOT NULL;

CREATE TABLE IF NOT EXISTS teacher_certifications (
    teacher_id INTEGER NOT NULL REFERENCES teachers(teacher_id) ON DELETE CASCADE,
    certification VARCHAR(255)
);
