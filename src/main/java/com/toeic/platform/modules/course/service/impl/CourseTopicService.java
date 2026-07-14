package com.toeic.platform.modules.course.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.course.dto.request.TopicUpsertRequest;
import com.toeic.platform.modules.course.dto.response.TopicResponse;
import com.toeic.platform.modules.course.entity.CourseLessonData;
import com.toeic.platform.modules.course.entity.CourseTopic;
import com.toeic.platform.modules.course.entity.LearningModule;
import com.toeic.platform.modules.course.enumeration.LearningModuleContentType;
import com.toeic.platform.modules.course.mapper.CourseMapper;
import com.toeic.platform.modules.course.repository.CourseTopicRepository;
import com.toeic.platform.modules.course.service.CourseAccessPolicy;
import com.toeic.platform.modules.course.service.CourseLessonDataService;
import com.toeic.platform.modules.course.service.CourseLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CourseTopicService {

    private final CourseTopicRepository courseTopicRepository;
    private final CourseMapper courseMapper;
    private final CourseLookupService lookupService;
    private final CourseAccessPolicy accessPolicy;
    private final CourseLessonDataService lessonDataService;

    @Transactional(readOnly = true)
    public TopicResponse getTopicDetail(String topicId) {
        CourseTopic topic = lookupService.getTopic(topicId);
        accessPolicy.validateCourseDetailAccess(topic.getModule().getStage().getCourse());
        return courseMapper.toTopicResponse(topic);
    }

    @Transactional(readOnly = true)
    public Optional<CourseTopic> findFirstTopicByType(LearningModule module, LearningModuleContentType topicType) {
        return courseTopicRepository.findFirstByModuleAndTopicTypeOrderByTopicIdAsc(module, topicType);
    }

    @Transactional
    public TopicResponse upsertTopic(String moduleId, TopicUpsertRequest request) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        LearningModuleContentType topicType = request.getTopicType();
        if (topicType == null) {
            throw new AppException(ErrorCode.TOPIC_TYPE_MISMATCH, "Topic type is required. Use VOCABULARY, GRAMMAR, READING, or LISTENING.");
        }

        CourseTopic topic = resolveTopicForUpsert(module, request.getId(), topicType);
        boolean existingTopic = topic.getTopicId() != null;
        if (!existingTopic) {
            topic.setModule(module);
            topic.setExternalId(lookupService.generateExternalId("topic"));
            module.getTopics().add(topic);
        }

        topic.setTitle(request.getTitle());
        topic.setTopicType(topicType);
        JsonNode normalizedData = lessonDataService.normalizeAndValidate(topicType, request.getData());
        if (existingTopic && topicType == LearningModuleContentType.VOCABULARY) {
            normalizedData = mergeVocabularyTopicData(topic, normalizedData);
        }
        upsertLessonData(topic, topicType, normalizedData, request.getMetadata());

        return courseMapper.toTopicResponse(courseTopicRepository.save(topic));
    }

    private CourseTopic resolveTopicForUpsert(
            LearningModule module,
            String topicId,
            LearningModuleContentType topicType
    ) {
        return lookupService.findTopicForUpsert(module, topicId)
                .or(() -> findReusableVocabularyTopic(module, topicId, topicType))
                .orElseGet(CourseTopic::new);
    }

    private Optional<CourseTopic> findReusableVocabularyTopic(
            LearningModule module,
            String topicId,
            LearningModuleContentType topicType
    ) {
        if (topicId != null && !topicId.isBlank()) {
            return Optional.empty();
        }
        if (topicType != LearningModuleContentType.VOCABULARY) {
            return Optional.empty();
        }
        return findFirstTopicByType(module, LearningModuleContentType.VOCABULARY);
    }

    private JsonNode mergeVocabularyTopicData(CourseTopic topic, JsonNode incomingData) {
        CourseLessonData lessonData = topic.getLessonData();
        JsonNode existingData = lessonData == null ? null : lessonDataService.readJson(lessonData.getDataJson());
        JsonNode mergedData = lessonDataService.mergeVocabularyData(existingData, incomingData);
        return lessonDataService.normalizeAndValidate(LearningModuleContentType.VOCABULARY, mergedData);
    }

    private void upsertLessonData(CourseTopic topic, LearningModuleContentType topicType, JsonNode normalizedData, JsonNode metadata) {
        CourseLessonData lessonData = topic.getLessonData();
        if (lessonData == null) {
            lessonData = new CourseLessonData();
            lessonData.setTopic(topic);
            topic.setLessonData(lessonData);
        }

        lessonData.setContentType(topicType);
        lessonData.setDataJson(lessonDataService.writeJson(normalizedData, CourseLessonDataService.DEFAULT_TOPIC_DATA));
        lessonData.setMetadataJson(lessonDataService.writeJson(metadata, null));
    }

    @Transactional
    public void deleteTopic(String topicId) {
        CourseTopic topic = lookupService.getTopic(topicId);
        accessPolicy.validateTeacherOwnership(topic.getModule().getStage().getCourse());
        topic.getModule().getTopics().remove(topic);
        courseTopicRepository.delete(topic);
    }
}
