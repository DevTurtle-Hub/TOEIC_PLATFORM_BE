package com.toeic.platform.modules.course.service;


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
import com.toeic.platform.modules.importer.dto.response.ImportDraftResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * Chỉ xử lý nghiệp vụ Course thuần.
 * Logic import đã được tách ra ImportModule.
 */
public interface CourseService {
    PageResponse<CourseResponse> getPublicCourses(int page, int size, CourseContentType contentType, String toeicBand, String searchQuery);

    CourseResponse getCourseDetail(Integer courseId);

    PageResponse<CourseResponse> getTeacherCourses(int page, int size);

    CourseResponse createCourse(CourseUpsertRequest request);

    CourseResponse updateCourse(Integer courseId, CourseUpsertRequest request);

    void deleteCourse(Integer courseId);

    StageResponse upsertStage(Integer courseId, StageUpsertRequest request);

    void deleteStage(String stageId);

    LearningModuleResponse upsertModule(String stageId, LearningModuleUpsertRequest request);

    void deleteModule(String moduleId);

    TopicResponse upsertTopic(String moduleId, TopicUpsertRequest request);

    TopicResponse getTopicDetail(String topicId);

    void deleteTopic(String topicId);

    TopicResponse importTopic(String moduleId, String title, String topicId, MultipartFile file, String passageText, String imageUrl);

    TopicResponse createGrammarDocumentTopic(String moduleId, String title, String topicId, MultipartFile file);

    ImportDraftResponse importQuestionDraft(String moduleId, String title, MultipartFile file, String passageText, String imageUrl);

    ImportDraftResponse getQuestionDraft(String moduleId, String draftId);

    ImportDraftResponse cancelQuestionDraft(String moduleId, String draftId);

    TopicResponse saveQuestionDraft(String moduleId, String draftId, TopicUpsertRequest request);

    ImportDraftResponse importVocabularyDraft(String moduleId, String title, MultipartFile file);

    ImportDraftResponse getVocabularyDraft(String moduleId, String draftId);

    ImportDraftResponse cancelVocabularyDraft(String moduleId, String draftId);

    TopicResponse saveVocabularyDraft(String moduleId, String draftId, TopicUpsertRequest request);

    EnrollmentResponse enrollFreeCourse(Integer courseId);

    EnrollmentResponse requestEnrollment(Integer courseId);

    PageResponse<EnrollmentResponse> getCourseEnrollments(Integer courseId, int page, int size);

    PageResponse<CourseResponse> getMyCourses(int page, int size);
}
