package com.toeic.platform.modules.course.repository;

import com.toeic.platform.modules.course.entity.Course;
import com.toeic.platform.modules.course.entity.CourseStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseStageRepository extends JpaRepository<CourseStage, Integer> {
    Optional<CourseStage> findByExternalId(String externalId);

    List<CourseStage> findAllByExternalId(String externalId);

    Optional<CourseStage> findByCourseAndExternalId(Course course, String externalId);
}
