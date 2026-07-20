package com.toeic.platform.modules.course.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
        String dataJson = lessonData == null ? null : lessonData.getDataJson();
        String metadataJson = lessonData == null ? null : lessonData.getMetadataJson();

        return TopicResponse.builder()
                .id(topic.getExternalId())
                .title(topic.getTitle())
                .contentType(resolveTopicContentType(topic, lessonData))
                .data(readJson(dataJson, true))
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
