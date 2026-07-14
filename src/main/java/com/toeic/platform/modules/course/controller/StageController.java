package com.toeic.platform.modules.course.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.modules.course.dto.request.LearningModuleUpsertRequest;
import com.toeic.platform.modules.course.dto.response.LearningModuleResponse;
import com.toeic.platform.modules.course.service.CourseService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stages")
@RequiredArgsConstructor
@Tag(name = "Course Stage", description = "APIs quản lý chương học")
public class StageController {

    private final CourseService courseService;

    @PostMapping("/{stageId}/modules")
    public ResponseEntity<ApiResponse<LearningModuleResponse>> upsertModule(
            @PathVariable String stageId,
            @Valid @RequestBody LearningModuleUpsertRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(courseService.upsertModule(stageId, request)));
    }

    @DeleteMapping("/{stageId}")
    public ResponseEntity<ApiResponse<Void>> deleteStage(@PathVariable String stageId) {
        courseService.deleteStage(stageId);
        return ResponseEntity.ok(ApiResponse.successMessage("Xóa chương học thành công!"));
    }
}
