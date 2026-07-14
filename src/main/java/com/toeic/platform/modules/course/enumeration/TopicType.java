package com.toeic.platform.modules.course.enumeration;

/**
 * Loại topic trong syllabus khóa học.
 * Mỗi topic trỏ sang một bảng nội dung tương ứng qua content_id.
 *
 * VOCABULARY : trỏ sang vocabulary_lessons
 * GRAMMAR    : trỏ sang grammar_lessons
 * LISTENING  : trỏ sang listening_lessons
 * READING    : trỏ sang reading_lessons
 * EXAM       : trỏ sang exams
 */
public enum TopicType {
    VOCABULARY,
    GRAMMAR,
    LISTENING,
    READING,
    EXAM
}
