package com.toeic.platform.modules.course.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.course.dto.response.CourseResponse;
import com.toeic.platform.modules.course.dto.response.CourseScheduleResponse;
import com.toeic.platform.modules.course.dto.response.EnrolledStudentResponse;
import com.toeic.platform.modules.course.dto.response.LearningModuleResponse;
import com.toeic.platform.modules.course.dto.response.StageResponse;
import com.toeic.platform.modules.course.dto.response.TeacherProfileResponse;
import com.toeic.platform.modules.course.dto.response.TopicResponse;
import com.toeic.platform.modules.course.entity.Course;
import com.toeic.platform.modules.course.entity.CourseEnrollment;
import com.toeic.platform.modules.course.entity.CourseLessonData;
import com.toeic.platform.modules.course.entity.CourseQuestion;
import com.toeic.platform.modules.course.entity.CourseQuestionOption;
import com.toeic.platform.modules.course.entity.CourseQuestionSet;
import com.toeic.platform.modules.course.entity.CourseSchedule;
import com.toeic.platform.modules.course.entity.CourseStage;
import com.toeic.platform.modules.course.entity.CourseTopic;
import com.toeic.platform.modules.course.entity.LearningModule;
import com.toeic.platform.modules.course.enumeration.CourseStatus;
import com.toeic.platform.modules.course.enumeration.LearningModuleContentType;
import com.toeic.platform.modules.teacher.entity.Teacher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class CourseMapper {

    private final ObjectMapper objectMapper;

    public CourseResponse toResponse(Course course) {
        Teacher teacher = course.getTeacher();
        User teacherUser = teacher == null ? null : teacher.getUser();

        List<StageResponse> stages = course.getStages() == null ? Collections.emptyList() :
                course.getStages().stream()
                        .sorted(Comparator.comparing(CourseStage::getOrderIndex))
                        .map(this::toStageResponse)
                        .toList();

        List<EnrolledStudentResponse> enrolledStudents = course.getEnrollments() == null ? Collections.emptyList() :
                course.getEnrollments().stream()
                        .map(this::toEnrolledStudentResponse)
                        .toList();

        return CourseResponse.builder()
                .id(course.getCourseId())
                .title(course.getTitle())
                .description(course.getDescription())
                .imageUrl(course.getImageUrl())
                .promotionalVideoUrl(course.getPromotionalVideoUrl())
                .requirements(course.getRequirements())
                .courseType(course.getCourseType())
                .contentType(course.getContentType())
                .toeicBand(course.getToeicBand())
                .topic(course.getTopic())
                .durationHours(course.getDurationHours())
                .price(course.getPrice())
                .originalPrice(course.getOriginalPrice())
                .hot(course.isHot())
                .tags(copySet(course.getTags()))
                .status(toFrontendStatus(course.getStatus()))
                .rawStatus(course.getStatus())
                .teacher(teacherUser == null ? null : teacherUser.getFullName())
                .teacherProfile(toTeacherProfileResponse(teacher))
                .enrolledStudents(enrolledStudents)
                .rating(course.getRating())
                .studentsCount(course.getStudentsCount())
                .stages(stages)
                .schedule(toScheduleResponse(course.getSchedule()))
                .build();
    }

    public StageResponse toStageResponse(CourseStage stage) {
        List<LearningModuleResponse> modules = stage.getModules() == null ? Collections.emptyList() :
                stage.getModules().stream()
                        .sorted(Comparator.comparing(LearningModule::getOrderIndex))
                        .map(this::toLearningModuleResponse)
                        .toList();

        return StageResponse.builder()
                .id(stage.getExternalId())
                .title(stage.getTitle())
                .description(stage.getDescription())
                .orderIndex(stage.getOrderIndex())
                .modules(modules)
                .build();
    }

    public LearningModuleResponse toLearningModuleResponse(LearningModule module) {
        List<TopicResponse> topics = module.getTopics() == null ? Collections.emptyList() :
                module.getTopics().stream()
                        .map(this::toTopicResponse)
                        .toList();

        return LearningModuleResponse.builder()
                .id(module.getExternalId())
                .title(module.getTitle())
                .description(module.getDescription())
                .orderIndex(module.getOrderIndex())
                .locked(module.isLocked())
                .isLocked(module.isLocked())
                .topics(topics)
                .build();
    }

    public TopicResponse toTopicResponse(CourseTopic topic) {
        CourseLessonData lessonData = topic.getLessonData();
        String metadataJson = lessonData == null ? null : lessonData.getMetadataJson();
        LearningModuleContentType contentType = resolveTopicContentType(topic, lessonData);

        return TopicResponse.builder()
                .id(topic.getExternalId())
                .title(topic.getTitle())
                .contentType(contentType)
                .data(resolveTopicData(topic, lessonData, contentType))
                .metadata(readJson(metadataJson, false))
                .build();
    }

    private LearningModuleContentType resolveTopicContentType(
            CourseTopic topic,
            CourseLessonData lessonData
    ) {
        if (lessonData != null && lessonData.getContentType() != null) {
            return lessonData.getContentType();
        }
        if (topic.getTopicType() != null) {
            return topic.getTopicType();
        }
        return null;
    }

    private JsonNode resolveTopicData(
            CourseTopic topic,
            CourseLessonData lessonData,
            LearningModuleContentType contentType
    ) {
        if (isQuestionBackedTopic(contentType)
                && topic.getQuestionSets() != null
                && !topic.getQuestionSets().isEmpty()) {
            return buildQuestionData(topic, contentType);
        }

        String dataJson = lessonData == null ? null : lessonData.getDataJson();
        return readJson(dataJson, true);
    }

    private JsonNode buildQuestionData(CourseTopic topic, LearningModuleContentType contentType) {
        ArrayNode data = objectMapper.createArrayNode();
        topic.getQuestionSets().stream()
                .sorted(Comparator.comparing(questionSet -> safeOrder(questionSet.getOrderIndex())))
                .forEach(questionSet -> appendQuestionSet(data, questionSet, contentType));
        return data;
    }

    private void appendQuestionSet(
            ArrayNode data,
            CourseQuestionSet questionSet,
            LearningModuleContentType contentType
    ) {
        if (contentType == LearningModuleContentType.LISTENING) {
            questionSet.getQuestions().stream()
                    .sorted(Comparator.comparing(question -> safeOrder(question.getOrderIndex())))
                    .forEach(question -> data.add(buildListeningItem(questionSet, question)));
            return;
        }

        ObjectNode item = buildQuestionSetItem(questionSet);
        ArrayNode questions = objectMapper.createArrayNode();
        questionSet.getQuestions().stream()
                .sorted(Comparator.comparing(question -> safeOrder(question.getOrderIndex())))
                .map(this::buildQuestionItem)
                .forEach(questions::add);
        item.set("questions", questions);
        data.add(item);
    }

    private ObjectNode buildListeningItem(CourseQuestionSet questionSet, CourseQuestion question) {
        ObjectNode item = buildQuestionSetItem(questionSet);
        appendQuestionFields(item, question);
        return item;
    }

    private ObjectNode buildQuestionSetItem(CourseQuestionSet questionSet) {
        ObjectNode item = objectMapper.createObjectNode();
        putIfPresent(item, "itemType", questionSet.getItemType());
        putIfPresent(item, "groupType", questionSet.getGroupType());
        if (questionSet.getToeicPart() != null) {
            item.put("toeicPart", questionSet.getToeicPart());
        }
        putIfPresent(item, "title", questionSet.getTitle());
        putIfPresent(item, "passageText", questionSet.getPassageText());
        putIfPresent(item, "transcript", questionSet.getTranscript());
        putIfPresent(item, "imageUrl", questionSet.getImageUrl());
        putIfPresent(item, "imageFileName", questionSet.getImageFileName());
        putIfPresent(item, "audioUrl", questionSet.getAudioUrl());
        putIfPresent(item, "audioFileName", questionSet.getAudioFileName());
        return item;
    }

    private ObjectNode buildQuestionItem(CourseQuestion question) {
        ObjectNode item = objectMapper.createObjectNode();
        appendQuestionFields(item, question);
        return item;
    }

    private void appendQuestionFields(ObjectNode item, CourseQuestion question) {
        putIfPresent(item, "id", question.getExternalId());
        putIfPresent(item, "question", question.getQuestionText());
        item.set("options", buildOptions(question));
        putIfPresent(item, "correctOption", question.getCorrectOption());
        putIfPresent(item, "explanation", question.getExplanation());
        putIfPresent(item, "difficulty", question.getDifficulty());
        if (question.getPartNumber() != null) {
            item.put("partNumber", question.getPartNumber());
        }
    }

    private ArrayNode buildOptions(CourseQuestion question) {
        ArrayNode options = objectMapper.createArrayNode();
        question.getOptions().stream()
                .sorted(Comparator.comparing(option -> safeOrder(option.getOrderIndex())))
                .map(CourseQuestionOption::getOptionText)
                .forEach(options::add);
        return options;
    }

    private boolean isQuestionBackedTopic(LearningModuleContentType contentType) {
        return contentType == LearningModuleContentType.READING
                || contentType == LearningModuleContentType.LISTENING;
    }

    private int safeOrder(Integer orderIndex) {
        return orderIndex == null ? 0 : orderIndex;
    }

    private void putIfPresent(ObjectNode node, String field, String value) {
        if (value != null && !value.isBlank()) {
            node.put(field, value);
        }
    }

    private CourseScheduleResponse toScheduleResponse(CourseSchedule schedule) {
        if (schedule == null) {
            return null;
        }

        return CourseScheduleResponse.builder()
                .deliveryMode(schedule.getDeliveryMode())
                .shift(schedule.getShift())
                .weekdays(copyList(schedule.getWeekdays()))
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .location(schedule.getLocation())
                .meetingUrl(schedule.getMeetingUrl())
                .startDate(schedule.getStartDate())
                .endDate(schedule.getEndDate())
                .maxStudents(schedule.getMaxStudents())
                .build();
    }

    private TeacherProfileResponse toTeacherProfileResponse(Teacher teacher) {
        if (teacher == null || teacher.getUser() == null) {
            return null;
        }

        return TeacherProfileResponse.builder()
                .teacherId(teacher.getTeacherId())
                .userId(teacher.getUser().getUserId())
                .name(teacher.getUser().getFullName())
                .email(teacher.getUser().getEmail())
                .phoneNumber(teacher.getUser().getPhoneNumber())
                .avatar(teacher.getAvatar())
                .coverUrl(teacher.getCoverUrl())
                .gender(teacher.getGender())
                .address(teacher.getAddress())
                .degree(teacher.getDegree())
                .major(teacher.getMajor())
                .university(teacher.getUniversity())
                .experienceYears(teacher.getExperienceYears())
                .certifications(copyList(teacher.getCertifications()))
                .bio(teacher.getBio())
                .rating(teacher.getRating() == null ? null : teacher.getRating().doubleValue())
                .totalStudents(teacher.getTotalStudents())
                .build();
    }

    private EnrolledStudentResponse toEnrolledStudentResponse(CourseEnrollment enrollment) {
        User user = enrollment.getUser();
        return EnrolledStudentResponse.builder()
                .id("st-" + user.getUserId())
                .name(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhoneNumber())
                .avatar(null)
                .joinedAt(enrollment.getJoinedAt())
                .progress(enrollment.getProgress())
                .online(false)
                .build();
    }

    private JsonNode readJson(String json, boolean defaultArray) {
        try {
            if (json == null || json.isBlank()) {
                return defaultArray ? objectMapper.createArrayNode() : null;
            }
            return objectMapper.readTree(json);
        } catch (Exception ignored) {
            return defaultArray ? objectMapper.createArrayNode() : null;
        }
    }

    private String toFrontendStatus(CourseStatus status) {
        if (status == null) {
            return "active";
        }

        return switch (status) {
            case PENDING_REVIEW -> "pending_review";
            case ACTIVE -> "active";
            case DRAFT -> "draft";
        };
    }

    private <T> List<T> copyList(List<T> values) {
        return values == null ? Collections.emptyList() : new ArrayList<>(values);
    }

    private <T> Set<T> copySet(Set<T> values) {
        return values == null ? Collections.emptySet() : new LinkedHashSet<>(values);
    }
}
