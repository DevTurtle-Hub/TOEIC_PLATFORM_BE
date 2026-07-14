package com.toeic.platform.modules.course.service.impl;

import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.modules.course.dto.request.CourseUpsertRequest;
import com.toeic.platform.modules.course.dto.request.LearningModuleUpsertRequest;
import com.toeic.platform.modules.course.dto.request.StageUpsertRequest;
import com.toeic.platform.modules.course.dto.request.TopicUpsertRequest;
import com.toeic.platform.modules.course.dto.response.CourseResponse;
import com.toeic.platform.modules.course.dto.response.EnrollmentResponse;
import com.toeic.platform.modules.course.dto.response.LearningModuleResponse;
import com.toeic.platform.modules.course.dto.response.StageResponse;
import com.toeic.platform.modules.course.dto.response.TopicResponse;
import com.toeic.platform.modules.course.enumeration.CourseContentType;
import com.toeic.platform.modules.course.service.CourseService;
import com.toeic.platform.modules.importer.dto.response.ImportDraftResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseManagementService courseManagementService;
    private final CourseStageService courseStageService;
    private final CourseLearningModuleService courseLearningModuleService;
    private final CourseTopicService courseTopicService;
    private final CourseContentService courseContentService;
    private final CourseEnrollmentService courseEnrollmentService;

    @Override
    public PageResponse<CourseResponse> getPublicCourses(
            int page,
            int size,
            CourseContentType contentType,
            String toeicBand,
            String searchQuery
    ) {
        return courseManagementService.getPublicCourses(page, size, contentType, toeicBand, searchQuery);
    }

    @Override
    public CourseResponse getCourseDetail(Integer courseId) {
        return courseManagementService.getCourseDetail(courseId);
    }

    @Override
    public PageResponse<CourseResponse> getTeacherCourses(int page, int size) {
        return courseManagementService.getTeacherCourses(page, size);
    }

    @Override
    public CourseResponse createCourse(CourseUpsertRequest request) {
        return courseManagementService.createCourse(request);
    }

    @Override
    public CourseResponse updateCourse(Integer courseId, CourseUpsertRequest request) {
        return courseManagementService.updateCourse(courseId, request);
    }

    @Override
    public void deleteCourse(Integer courseId) {
        courseManagementService.deleteCourse(courseId);
    }

    @Override
    public StageResponse upsertStage(Integer courseId, StageUpsertRequest request) {
        return courseStageService.upsertStage(courseId, request);
    }

    @Override
    public void deleteStage(String stageId) {
        courseStageService.deleteStage(stageId);
    }

    @Override
    public LearningModuleResponse upsertModule(String stageId, LearningModuleUpsertRequest request) {
        return courseLearningModuleService.upsertModule(stageId, request);
    }

    @Override
    public void deleteModule(String moduleId) {
        courseLearningModuleService.deleteModule(moduleId);
    }

    @Override
    public TopicResponse upsertTopic(String moduleId, TopicUpsertRequest request) {
        return courseTopicService.upsertTopic(moduleId, request);
    }

    @Override
    public TopicResponse getTopicDetail(String topicId) {
        return courseTopicService.getTopicDetail(topicId);
    }

    @Override
    public void deleteTopic(String topicId) {
        courseTopicService.deleteTopic(topicId);
    }

    @Override
    public TopicResponse importTopic(String moduleId, String title, String topicId, MultipartFile file, String passageText, String imageUrl) {
        return courseContentService.importTopic(moduleId, title, topicId, file, passageText, imageUrl);
    }

    @Override
    public TopicResponse createGrammarDocumentTopic(String moduleId, String title, String topicId, MultipartFile file) {
        return courseContentService.createGrammarDocumentTopic(moduleId, title, topicId, file);
    }

    @Override
    public ImportDraftResponse importQuestionDraft(String moduleId, String title, MultipartFile file, String passageText, String imageUrl) {
        return courseContentService.importQuestionDraft(moduleId, title, file, passageText, imageUrl);
    }

    @Override
    public ImportDraftResponse getQuestionDraft(String moduleId, String draftId) {
        return courseContentService.getQuestionDraft(moduleId, draftId);
    }

    @Override
    public ImportDraftResponse cancelQuestionDraft(String moduleId, String draftId) {
        return courseContentService.cancelQuestionDraft(moduleId, draftId);
    }

    @Override
    public TopicResponse saveQuestionDraft(String moduleId, String draftId, TopicUpsertRequest request) {
        return courseContentService.saveQuestionDraft(moduleId, draftId, request);
    }

    @Override
    public ImportDraftResponse importVocabularyDraft(String moduleId, String title, MultipartFile file) {
        return courseContentService.importVocabularyDraft(moduleId, title, file);
    }

    @Override
    public ImportDraftResponse getVocabularyDraft(String moduleId, String draftId) {
        return courseContentService.getVocabularyDraft(moduleId, draftId);
    }

    @Override
    public ImportDraftResponse cancelVocabularyDraft(String moduleId, String draftId) {
        return courseContentService.cancelVocabularyDraft(moduleId, draftId);
    }

    @Override
    public TopicResponse saveVocabularyDraft(String moduleId, String draftId, TopicUpsertRequest request) {
        return courseContentService.saveVocabularyDraft(moduleId, draftId, request);
    }

    @Override
    public EnrollmentResponse enrollFreeCourse(Integer courseId) {
        return courseEnrollmentService.enrollFreeCourse(courseId);
    }

    @Override
    public EnrollmentResponse requestEnrollment(Integer courseId) {
        return courseEnrollmentService.requestEnrollment(courseId);
    }

    @Override
    public PageResponse<EnrollmentResponse> getCourseEnrollments(Integer courseId, int page, int size) {
        return courseEnrollmentService.getCourseEnrollments(courseId, page, size);
    }

    @Override
    public PageResponse<CourseResponse> getMyCourses(int page, int size) {
        return courseManagementService.getMyCourses(page, size);
    }
}
