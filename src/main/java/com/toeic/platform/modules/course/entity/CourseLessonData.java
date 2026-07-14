package com.toeic.platform.modules.course.entity;

import com.toeic.platform.common.entity.BaseEntity;
import com.toeic.platform.modules.course.enumeration.LearningModuleContentType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "course_lesson_data",
        uniqueConstraints = @UniqueConstraint(name = "uk_lesson_data_topic", columnNames = "topic_id")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseLessonData extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lesson_data_id")
    private Integer lessonDataId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false, unique = true)
    private CourseTopic topic;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_type", nullable = false, length = 30)
    private LearningModuleContentType contentType;

    @Column(name = "data_json", nullable = false, columnDefinition = "TEXT")
    private String dataJson = "[]";

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;
}
