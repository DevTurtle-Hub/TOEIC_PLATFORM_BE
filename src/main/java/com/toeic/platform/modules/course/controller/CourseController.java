package com.toeic.platform.modules.course.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.modules.course.dto.request.CourseUpsertRequest;
import com.toeic.platform.modules.course.dto.request.StageUpsertRequest;
import com.toeic.platform.modules.course.dto.response.CourseResponse;
import com.toeic.platform.modules.course.dto.response.EnrollmentResponse;
import com.toeic.platform.modules.course.dto.response.StageResponse;
import com.toeic.platform.modules.course.enumeration.CourseContentType;
import com.toeic.platform.modules.course.service.CourseService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Tag(name = "Course", description = "APIs quản lý khóa học")
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> getPublicCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) CourseContentType contentType,
            @RequestParam(required = false) String toeicBand,
            @RequestParam(required = false) String searchQuery
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                courseService.getPublicCourses(page, size, contentType, toeicBand, searchQuery)
        ));
    }

    @GetMapping("/{id:[0-9]+}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseDetail(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.success(courseService.getCourseDetail(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(
            @Valid @RequestBody CourseUpsertRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(courseService.createCourse(request)));
    }

    @PutMapping("/{id:[0-9]+}")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Integer id,
            @Valid @RequestBody CourseUpsertRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Cập nhật khóa học thành công!",
                courseService.updateCourse(id, request)
        ));
    }

    @DeleteMapping("/{id:[0-9]+}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Integer id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok(ApiResponse.successMessage("Xóa khóa học thành công!"));
    }

    @PostMapping("/{id:[0-9]+}/stages")
    public ResponseEntity<ApiResponse<StageResponse>> upsertStage(
            @PathVariable Integer id,
            @Valid @RequestBody StageUpsertRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(courseService.upsertStage(id, request)));
    }

    @PostMapping("/{id:[0-9]+}/enroll")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enrollFreeCourse(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.success(courseService.enrollFreeCourse(id)));
    }

    @PostMapping("/{id:[0-9]+}/request-enrollment")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> requestEnrollment(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.success(courseService.requestEnrollment(id)));
    }

    @GetMapping("/my-courses")
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> getMyCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(courseService.getMyCourses(page, size)));
    }
}

