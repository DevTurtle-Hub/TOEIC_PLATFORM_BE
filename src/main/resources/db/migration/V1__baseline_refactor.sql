-- =============================================================================
-- V1 — Baseline migration sau refactoring
-- Môi trường: Hibernate ddl-auto=update đang chạy nên các bảng mới sẽ tự tạo.
-- File này dùng làm baseline documentation + để switch sang Flyway sau này.
-- =============================================================================

-- ─── 1. DROP các bảng cũ không còn dùng ─────────────────────────────────────

-- lesson_items thuộc LessonItem entity (đã xóa)
DROP TABLE IF EXISTS lesson_items;

-- lesson_contents thuộc LessonContent entity (đã xóa, tách thành 3 bảng riêng)
DROP TABLE IF EXISTS lesson_contents;

-- toeic_questions thuộc ToeicQuestion entity (đã xóa, thay bằng exam_questions)
DROP TABLE IF EXISTS toeic_questions;

-- toeic_quizzes thuộc ToeicQuiz entity (đã xóa, thay bằng exams)
DROP TABLE IF EXISTS toeic_quizzes;

-- import_draft_items — draft pattern đã loại bỏ
DROP TABLE IF EXISTS import_draft_items;

-- ─── 2. ALTER vocabulary_words — đổi schema ──────────────────────────────────

-- Đổi tên cột phonetic → ipa
ALTER TABLE vocabulary_words RENAME COLUMN phonetic TO ipa;

-- Đổi tên cột example → example_sentence, thêm example_translation
ALTER TABLE vocabulary_words RENAME COLUMN example TO example_sentence;
ALTER TABLE vocabulary_words ADD COLUMN IF NOT EXISTS example_translation TEXT;

-- ─── 3. ALTER course_topics — đổi PRACTICE → EXAM ───────────────────────────
UPDATE course_topics SET topic_type = 'EXAM' WHERE topic_type = 'PRACTICE';

-- ─── 4. Các bảng MỚI (Hibernate tự tạo, ghi ở đây để documentation) ─────────
--
-- grammar_lessons   : id, title, file_url, created_at, updated_at, created_by, updated_by
-- listening_lessons : id, title, audio_url, image_url + audit cols
-- listening_questions: id, content, explanation, listening_lesson_id
-- listening_answers  : id, content, is_correct, question_id
-- reading_lessons   : id, title, passage + audit cols
-- reading_questions  : id, content, explanation, reading_lesson_id
-- reading_answers    : id, content, is_correct, question_id
-- exams              : id, title, exam_type, lesson_id, chapter_id + audit cols
-- exam_questions     : id, content, explanation, exam_id
-- exam_answers       : id, content, is_correct, question_id
--
-- =============================================================================
