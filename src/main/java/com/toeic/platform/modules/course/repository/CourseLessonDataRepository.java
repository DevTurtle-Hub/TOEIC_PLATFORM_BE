package com.toeic.platform.modules.course.repository;

import com.toeic.platform.modules.course.entity.CourseLessonData;
import com.toeic.platform.modules.course.entity.CourseTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseLessonDataRepository extends JpaRepository<CourseLessonData, Integer> {
    Optional<CourseLessonData> findByTopic(CourseTopic topic);
}
