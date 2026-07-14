package com.toeic.platform.modules.course.repository;

import com.toeic.platform.modules.course.entity.CourseStage;
import com.toeic.platform.modules.course.entity.LearningModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LearningModuleRepository extends JpaRepository<LearningModule, Integer> {
    Optional<LearningModule> findByExternalId(String externalId);

    List<LearningModule> findAllByExternalId(String externalId);

    Optional<LearningModule> findByStageAndExternalId(CourseStage stage, String externalId);
}
