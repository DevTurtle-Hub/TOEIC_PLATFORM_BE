package com.toeic.platform.modules.course.service;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.course.entity.Course;
import com.toeic.platform.modules.course.entity.CourseStage;
import com.toeic.platform.modules.course.entity.CourseTopic;
import com.toeic.platform.modules.course.entity.LearningModule;
import com.toeic.platform.modules.course.repository.CourseRepository;
import com.toeic.platform.modules.course.repository.CourseStageRepository;
import com.toeic.platform.modules.course.repository.CourseTopicRepository;
import com.toeic.platform.modules.course.repository.LearningModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CourseLookupService {

    private final CourseRepository courseRepository;
    private final CourseStageRepository courseStageRepository;
    private final LearningModuleRepository learningModuleRepository;
    private final CourseTopicRepository courseTopicRepository;

    public Course getCourse(Integer courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new AppException(ErrorCode.COURSE_NOT_FOUND));
    }

    public CourseStage getStage(String stageId) {
        return parseId(stageId)
                .flatMap(courseStageRepository::findById)
                .or(() -> findSingleStageByExternalId(stageId))
                .orElseThrow(() -> new AppException(ErrorCode.SECTION_NOT_FOUND));
    }

    public LearningModule getModule(String moduleId) {
        return parseId(moduleId)
                .flatMap(learningModuleRepository::findById)
                .or(() -> findSingleModuleByExternalId(moduleId))
                .orElseThrow(() -> new AppException(ErrorCode.LESSON_NOT_FOUND));
    }

    public CourseTopic getTopic(String topicId) {
        return parseId(topicId)
                .flatMap(courseTopicRepository::findById)
                .or(() -> findSingleTopicByExternalId(topicId))
                .orElseThrow(() -> new AppException(ErrorCode.TOPIC_NOT_FOUND));
    }

    public Optional<CourseStage> findStageForUpsert(Course course, String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return parseId(id)
                .flatMap(courseStageRepository::findById)
                .filter(stage -> stage.getCourse().getCourseId().equals(course.getCourseId()))
                .or(() -> courseStageRepository.findByCourseAndExternalId(course, id));
    }

    public Optional<LearningModule> findModuleForUpsert(CourseStage stage, String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return parseId(id)
                .flatMap(learningModuleRepository::findById)
                .filter(module -> module.getStage().getStageId().equals(stage.getStageId()))
                .or(() -> learningModuleRepository.findByStageAndExternalId(stage, id));
    }

    public Optional<CourseTopic> findTopicForUpsert(LearningModule module, String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return parseId(id)
                .flatMap(courseTopicRepository::findById)
                .filter(topic -> topic.getModule().getModuleId().equals(module.getModuleId()))
                .or(() -> courseTopicRepository.findByModuleAndExternalId(module, id));
    }

    public String generateExternalId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private Optional<CourseStage> findSingleStageByExternalId(String externalId) {
        List<CourseStage> matches = courseStageRepository.findAllByExternalId(externalId);
        if (matches.size() > 1) {
            throw new AppException(ErrorCode.SECTION_NOT_FOUND, "Stage id is ambiguous. Use the numeric id or the backend returned id.");
        }
        return matches.stream().findFirst();
    }

    private Optional<LearningModule> findSingleModuleByExternalId(String externalId) {
        List<LearningModule> matches = learningModuleRepository.findAllByExternalId(externalId);
        if (matches.size() > 1) {
            throw new AppException(ErrorCode.LESSON_NOT_FOUND, "Module id is ambiguous. Use the numeric id or the backend returned id.");
        }
        return matches.stream().findFirst();
    }

    private Optional<CourseTopic> findSingleTopicByExternalId(String externalId) {
        List<CourseTopic> matches = courseTopicRepository.findAllByExternalId(externalId);
        if (matches.size() > 1) {
            throw new AppException(ErrorCode.TOPIC_NOT_FOUND, "Topic id is ambiguous. Use the numeric id or the backend returned id.");
        }
        return matches.stream().findFirst();
    }

    private Optional<Integer> parseId(String rawId) {
        if (rawId == null || rawId.isBlank()) {
            return Optional.empty();
        }

        try {
            return Optional.of(Integer.parseInt(rawId.trim()));
        } catch (NumberFormatException ignored) {
            return Optional.empty();
        }
    }
}
