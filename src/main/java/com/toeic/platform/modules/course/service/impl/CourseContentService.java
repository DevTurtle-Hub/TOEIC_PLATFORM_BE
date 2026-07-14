package com.toeic.platform.modules.course.service.impl;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.toeic.platform.common.dto.response.FileUploadResponse;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.service.CloudinaryUploadService;
import com.toeic.platform.modules.course.dto.request.TopicUpsertRequest;
import com.toeic.platform.modules.course.dto.response.TopicResponse;
import com.toeic.platform.modules.course.entity.LearningModule;
import com.toeic.platform.modules.course.enumeration.LearningModuleContentType;
import com.toeic.platform.modules.course.service.CourseAccessPolicy;
import com.toeic.platform.modules.course.service.CourseLessonDataService;
import com.toeic.platform.modules.course.service.CourseLookupService;
import com.toeic.platform.modules.importer.service.CourseImportDataService;
import com.toeic.platform.modules.importer.dto.response.ImportDraftResponse;
import com.toeic.platform.modules.importer.entity.ImportDraft;
import com.toeic.platform.modules.importer.service.ImportDraftService;
import com.toeic.platform.modules.importer.service.SpreadsheetImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class CourseContentService {

    private final CourseTopicService courseTopicService;
    private final CourseLookupService lookupService;
    private final CourseAccessPolicy accessPolicy;
    private final CourseLessonDataService lessonDataService;
    private final SpreadsheetImportService spreadsheetImportService;
    private final CourseImportDataService courseImportDataService;
    private final ImportDraftService importDraftService;
    private final CloudinaryUploadService cloudinaryUploadService;

    @Transactional
    public TopicResponse importTopic(String moduleId, String title, String topicId, MultipartFile file, String passageText, String imageUrl) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        throw new AppException(
                ErrorCode.UNSUPPORTED_EXCEL_TEMPLATE,
                "Generic topic import is disabled. Choose topic type first, then use the dedicated draft/upload endpoint."
        );
    }

    @Transactional
    public TopicResponse createGrammarDocumentTopic(String moduleId, String title, String topicId, MultipartFile file) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        FileUploadResponse upload = cloudinaryUploadService.uploadDocument(file);
        TopicUpsertRequest request = new TopicUpsertRequest();
        request.setId(topicId);
        request.setTitle(title);
        request.setTopicType(LearningModuleContentType.GRAMMAR);
        request.setData(lessonDataService.buildGrammarDocumentData(title, upload));
        return courseTopicService.upsertTopic(moduleId, request);
    }

    @Transactional
    public ImportDraftResponse importQuestionDraft(
            String moduleId,
            String title,
            MultipartFile file,
            String passageText,
            String imageUrl
    ) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        ArrayNode data = courseImportDataService.buildReadingData(spreadsheetImportService.readRows(file), passageText, imageUrl);
        return importDraftService.createDraft(
                "READING_QUESTION",
                "LEARNING_MODULE",
                module.getExternalId(),
                title,
                data
        );
    }

    @Transactional(readOnly = true)
    public ImportDraftResponse getQuestionDraft(String moduleId, String draftId) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        return importDraftService.toResponse(getDraftForModule(module, draftId, "READING_QUESTION", "question"));
    }

    @Transactional
    public ImportDraftResponse cancelQuestionDraft(String moduleId, String draftId) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        getDraftForModule(module, draftId, "READING_QUESTION", "question");
        return importDraftService.cancelDraft(draftId);
    }

    @Transactional
    public TopicResponse saveQuestionDraft(String moduleId, String draftId, TopicUpsertRequest request) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        ImportDraft draft = getDraftForModule(module, draftId, "READING_QUESTION", "question");
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            request.setTitle(draft.getTitle());
        }
        if (request.getData() == null || request.getData().isNull()) {
            request.setData(importDraftService.readPayload(draft));
        }
        request.setTopicType(LearningModuleContentType.READING);

        TopicResponse response = courseTopicService.upsertTopic(moduleId, request);
        importDraftService.markSaved(draftId);
        return response;
    }

    @Transactional
    public ImportDraftResponse importVocabularyDraft(String moduleId, String title, MultipartFile file) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        ArrayNode data = courseImportDataService.buildVocabularyData(spreadsheetImportService.readRows(file));
        return importDraftService.createDraft(
                "VOCABULARY",
                "LEARNING_MODULE",
                module.getExternalId(),
                title,
                data
        );
    }

    @Transactional(readOnly = true)
    public ImportDraftResponse getVocabularyDraft(String moduleId, String draftId) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        return importDraftService.toResponse(getDraftForModule(module, draftId, "VOCABULARY", "vocabulary"));
    }

    @Transactional
    public ImportDraftResponse cancelVocabularyDraft(String moduleId, String draftId) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        getDraftForModule(module, draftId, "VOCABULARY", "vocabulary");
        return importDraftService.cancelDraft(draftId);
    }

    @Transactional
    public TopicResponse saveVocabularyDraft(String moduleId, String draftId, TopicUpsertRequest request) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());

        ImportDraft draft = getDraftForModule(module, draftId, "VOCABULARY", "vocabulary");
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            request.setTitle(draft.getTitle());
        }
        if (request.getData() == null || request.getData().isNull()) {
            request.setData(importDraftService.readPayload(draft));
        }
        request.setTopicType(LearningModuleContentType.VOCABULARY);

        TopicResponse response = courseTopicService.upsertTopic(moduleId, request);
        importDraftService.markSaved(draftId);
        return response;
    }

    private ImportDraft getDraftForModule(LearningModule module, String draftId, String importType, String label) {
        ImportDraft draft = importDraftService.getDraft(draftId);
        if (!importType.equals(draft.getImportType())
                || !"LEARNING_MODULE".equals(draft.getTargetType())
                || !module.getExternalId().equals(draft.getTargetId())) {
            throw new AppException(ErrorCode.INVALID_TOKEN, "Import draft does not belong to this " + label + " module.");
        }
        return draft;
    }

}
