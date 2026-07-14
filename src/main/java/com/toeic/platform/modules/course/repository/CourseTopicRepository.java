package com.toeic.platform.modules.course.repository;

import com.toeic.platform.modules.course.entity.CourseTopic;
import com.toeic.platform.modules.course.entity.LearningModule;
import com.toeic.platform.modules.course.enumeration.LearningModuleContentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseTopicRepository extends JpaRepository<CourseTopic, Integer> {
    Optional<CourseTopic> findByExternalId(String externalId);

    List<CourseTopic> findAllByExternalId(String externalId);

    Optional<CourseTopic> findByModuleAndExternalId(LearningModule module, String externalId);

    Optional<CourseTopic> findFirstByModuleAndTopicTypeOrderByTopicIdAsc(
            LearningModule module,
            LearningModuleContentType topicType
    );
}
