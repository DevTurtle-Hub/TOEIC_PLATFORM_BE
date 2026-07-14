package com.toeic.platform.modules.course.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.modules.course.dto.request.TopicUpsertRequest;
import com.toeic.platform.modules.course.dto.response.TopicResponse;
import com.toeic.platform.modules.course.service.CourseService;
import com.toeic.platform.modules.importer.dto.response.ImportDraftResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
@Tag(name = "Learning Module", description = "APIs quản lý bài học và dữ liệu 4 kỹ năng")
public class LearningModuleController {

    private final CourseService courseService;

    @PostMapping("/{moduleId}/topics")
    public ResponseEntity<ApiResponse<TopicResponse>> upsertTopic(
            @PathVariable String moduleId,
            @Valid @RequestBody TopicUpsertRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(courseService.upsertTopic(moduleId, request)));
    }

    @DeleteMapping("/{moduleId}")
    public ResponseEntity<ApiResponse<Void>> deleteModule(@PathVariable String moduleId) {
        courseService.deleteModule(moduleId);
        return ResponseEntity.ok(ApiResponse.successMessage("Xóa bài học thành công!"));
    }

    @DeleteMapping("/topics/{topicId}")
    public ResponseEntity<ApiResponse<Void>> deleteTopic(@PathVariable String topicId) {
        courseService.deleteTopic(topicId);
        return ResponseEntity.ok(ApiResponse.successMessage("Xóa nội dung học thành công!"));
    }

    @PostMapping(value = "/{moduleId}/topics/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<TopicResponse>> importTopic(
            @PathVariable String moduleId,
            @RequestParam String title,
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String passageText,
            @RequestParam(required = false) String imageUrl,
            @RequestPart("file") MultipartFile file
    ) {
        TopicResponse response = courseService.importTopic(moduleId, title, id, file, passageText, imageUrl);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping(value = "/{moduleId}/topics/vocabulary/import-draft", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ImportDraftResponse>> importVocabularyDraft(
            @PathVariable String moduleId,
            @RequestParam String title,
            @RequestPart("file") MultipartFile file
    ) {
        ImportDraftResponse response = courseService.importVocabularyDraft(moduleId, title, file);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping(value = "/{moduleId}/topics/questions/import-draft", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ImportDraftResponse>> importQuestionDraft(
            @PathVariable String moduleId,
            @RequestParam String title,
            @RequestParam(required = false) String passageText,
            @RequestParam(required = false) String imageUrl,
            @RequestPart("file") MultipartFile file
    ) {
        ImportDraftResponse response = courseService.importQuestionDraft(moduleId, title, file, passageText, imageUrl);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{moduleId}/topics/questions/import-draft/{draftId}")
    public ResponseEntity<ApiResponse<ImportDraftResponse>> getQuestionDraft(
            @PathVariable String moduleId,
            @PathVariable String draftId
    ) {
        ImportDraftResponse response = courseService.getQuestionDraft(moduleId, draftId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{moduleId}/topics/questions/import-draft/{draftId}")
    public ResponseEntity<ApiResponse<ImportDraftResponse>> cancelQuestionDraft(
            @PathVariable String moduleId,
            @PathVariable String draftId
    ) {
        ImportDraftResponse response = courseService.cancelQuestionDraft(moduleId, draftId);
        return ResponseEntity.ok(ApiResponse.success("Hủy bản nháp import câu hỏi thành công!", response));
    }

    @PostMapping("/{moduleId}/topics/questions/import-draft/{draftId}/save")
    public ResponseEntity<ApiResponse<TopicResponse>> saveQuestionDraft(
            @PathVariable String moduleId,
            @PathVariable String draftId,
            @Valid @RequestBody TopicUpsertRequest request
    ) {
        TopicResponse response = courseService.saveQuestionDraft(moduleId, draftId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{moduleId}/topics/vocabulary/import-draft/{draftId}")
    public ResponseEntity<ApiResponse<ImportDraftResponse>> getVocabularyDraft(
            @PathVariable String moduleId,
            @PathVariable String draftId
    ) {
        ImportDraftResponse response = courseService.getVocabularyDraft(moduleId, draftId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{moduleId}/topics/vocabulary/import-draft/{draftId}")
    public ResponseEntity<ApiResponse<ImportDraftResponse>> cancelVocabularyDraft(
            @PathVariable String moduleId,
            @PathVariable String draftId
    ) {
        ImportDraftResponse response = courseService.cancelVocabularyDraft(moduleId, draftId);
        return ResponseEntity.ok(ApiResponse.success("Hủy bản nháp import thành công!", response));
    }

    @PostMapping("/{moduleId}/topics/vocabulary/import-draft/{draftId}/save")
    public ResponseEntity<ApiResponse<TopicResponse>> saveVocabularyDraft(
            @PathVariable String moduleId,
            @PathVariable String draftId,
            @Valid @RequestBody TopicUpsertRequest request
    ) {
        TopicResponse response = courseService.saveVocabularyDraft(moduleId, draftId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping(value = "/{moduleId}/topics/grammar-document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<TopicResponse>> createGrammarDocumentTopic(
            @PathVariable String moduleId,
            @RequestParam String title,
            @RequestParam(required = false) String id,
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(ApiResponse.success(courseService.createGrammarDocumentTopic(moduleId, title, id, file)));
    }
}
