package com.toeic.platform.modules.course.service.impl;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.JsonNode;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.course.dto.request.TopicUpsertRequest;
import com.toeic.platform.modules.course.dto.response.TopicResponse;
import com.toeic.platform.modules.course.entity.CourseLessonData;
import com.toeic.platform.modules.course.entity.CourseQuestion;
import com.toeic.platform.modules.course.entity.CourseQuestionOption;
import com.toeic.platform.modules.course.entity.CourseQuestionSet;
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
        if (isQuestionBackedTopic(topicType)) {
            replaceQuestionData(topic, topicType, normalizedData);
        } else {
            topic.getQuestionSets().clear();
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
        String dataJson = isQuestionBackedTopic(topicType)
                ? CourseLessonDataService.DEFAULT_TOPIC_DATA
                : lessonDataService.writeJson(normalizedData, CourseLessonDataService.DEFAULT_TOPIC_DATA);
        lessonData.setDataJson(dataJson);
        lessonData.setMetadataJson(lessonDataService.writeJson(metadata, null));
    }

    private void replaceQuestionData(
            CourseTopic topic,
            LearningModuleContentType topicType,
            JsonNode normalizedData
    ) {
        topic.getQuestionSets().clear();
        if (normalizedData == null || !normalizedData.isArray()) {
            return;
        }

        for (int index = 0; index < normalizedData.size(); index++) {
            JsonNode item = normalizedData.get(index);
            if (topicType == LearningModuleContentType.READING) {
                topic.getQuestionSets().add(buildReadingQuestionSet(topic, item, index));
            } else if (topicType == LearningModuleContentType.LISTENING) {
                topic.getQuestionSets().add(buildListeningQuestionSet(topic, item, index));
            }
        }
    }

    private CourseQuestionSet buildReadingQuestionSet(CourseTopic topic, JsonNode item, int orderIndex) {
        CourseQuestionSet questionSet = buildQuestionSet(topic, LearningModuleContentType.READING, item, orderIndex);
        JsonNode questions = item.path("questions");
        for (int index = 0; index < questions.size(); index++) {
            questionSet.getQuestions().add(buildQuestion(questionSet, questions.get(index), index));
        }
        return questionSet;
    }

    private CourseQuestionSet buildListeningQuestionSet(CourseTopic topic, JsonNode item, int orderIndex) {
        CourseQuestionSet questionSet = buildQuestionSet(topic, LearningModuleContentType.LISTENING, item, orderIndex);
        questionSet.getQuestions().add(buildQuestion(questionSet, item, 0));
        return questionSet;
    }

    private CourseQuestionSet buildQuestionSet(
            CourseTopic topic,
            LearningModuleContentType topicType,
            JsonNode item,
            int orderIndex
    ) {
        CourseQuestionSet questionSet = new CourseQuestionSet();
        questionSet.setTopic(topic);
        questionSet.setContentType(topicType);
        questionSet.setItemType(textOrDefault(item, "itemType", topicType.name()));
        questionSet.setGroupType(text(item, "groupType"));
        questionSet.setToeicPart(integer(item, "toeicPart"));
        questionSet.setTitle(text(item, "title"));
        questionSet.setPassageText(text(item, "passageText"));
        questionSet.setTranscript(text(item, "transcript"));
        questionSet.setImageUrl(text(item, "imageUrl"));
        questionSet.setImageFileName(text(item, "imageFileName"));
        questionSet.setAudioUrl(text(item, "audioUrl"));
        questionSet.setAudioFileName(text(item, "audioFileName"));
        questionSet.setOrderIndex(orderIndex);
        return questionSet;
    }

    private CourseQuestion buildQuestion(CourseQuestionSet questionSet, JsonNode item, int orderIndex) {
        CourseQuestion question = new CourseQuestion();
        question.setQuestionSet(questionSet);
        question.setExternalId(text(item, "id"));
        question.setQuestionText(textOrDefault(item, "question", ""));
        question.setCorrectOption(textOrDefault(item, "correctOption", ""));
        question.setExplanation(text(item, "explanation"));
        question.setDifficulty(text(item, "difficulty"));
        question.setPartNumber(integer(item, "partNumber"));
        question.setOrderIndex(orderIndex);

        JsonNode options = item.path("options");
        if (options.isArray()) {
            for (int index = 0; index < options.size(); index++) {
                String label = optionLabel(index);
                String optionText = options.get(index).asText("");
                question.getOptions().add(buildQuestionOption(question, label, optionText, index));
            }
        }
        return question;
    }

    private CourseQuestionOption buildQuestionOption(
            CourseQuestion question,
            String label,
            String optionText,
            int orderIndex
    ) {
        CourseQuestionOption option = new CourseQuestionOption();
        option.setQuestion(question);
        option.setLabel(label);
        option.setOptionText(optionText);
        option.setCorrect(matchesCorrectOption(question.getCorrectOption(), label, optionText, orderIndex));
        option.setOrderIndex(orderIndex);
        return option;
    }

    private boolean matchesCorrectOption(String correctOption, String label, String optionText, int optionIndex) {
        if (correctOption == null) {
            return false;
        }
        String normalizedCorrect = correctOption.trim();
        return normalizedCorrect.equalsIgnoreCase(label)
                || normalizedCorrect.equalsIgnoreCase(String.valueOf(optionIndex + 1))
                || normalizedCorrect.equalsIgnoreCase(optionText == null ? "" : optionText.trim());
    }

    private boolean isQuestionBackedTopic(LearningModuleContentType topicType) {
        return topicType == LearningModuleContentType.READING
                || topicType == LearningModuleContentType.LISTENING;
    }

    private String optionLabel(int index) {
        return String.valueOf((char) ('A' + index));
    }

    private String text(JsonNode node, String field) {
        if (node == null || node.path(field).asText("").isBlank()) {
            return null;
        }
        return node.path(field).asText().trim();
    }

    private String textOrDefault(JsonNode node, String field, String defaultValue) {
        String value = text(node, field);
        return value == null ? defaultValue : value;
    }

    private Integer integer(JsonNode node, String field) {
        if (node == null || !node.hasNonNull(field)) {
            return null;
        }
        if (node.path(field).canConvertToInt()) {
            return node.path(field).asInt();
        }
        try {
            return Integer.parseInt(node.path(field).asText().trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    @Transactional
    public void deleteTopic(String topicId) {
        CourseTopic topic = lookupService.getTopic(topicId);
        accessPolicy.validateTeacherOwnership(topic.getModule().getStage().getCourse());
        topic.getModule().getTopics().remove(topic);
        courseTopicRepository.delete(topic);
    }
}
