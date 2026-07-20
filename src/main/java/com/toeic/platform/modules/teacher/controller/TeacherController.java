package com.toeic.platform.modules.teacher.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.modules.course.dto.response.CourseResponse;
import com.toeic.platform.modules.course.dto.response.EnrollmentResponse;
import com.toeic.platform.modules.course.service.CourseService;
import com.toeic.platform.modules.teacher.constant.TeacherConstant;
import com.toeic.platform.modules.teacher.dto.request.TeacherProfileUpdateRequest;
import com.toeic.platform.modules.teacher.dto.request.TeacherRegisterRequest;

import com.toeic.platform.modules.teacher.dto.response.TeacherResponse;
import com.toeic.platform.modules.teacher.service.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {
    private final TeacherService teacherService;
    private final CourseService courseService;

    @PostMapping("/register")
    @Operation(summary = "Đăng ký tài khoản Giáo viên", description = "Tạo tài khoản hệ thống kèm hồ sơ chứng chỉ chuyên môn và kích hoạt ngay.")
    public ResponseEntity<ApiResponse<String>> registerTeacher(@Valid @RequestBody TeacherRegisterRequest request) {
        teacherService.registerTeacher(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.successMessage(TeacherConstant.MSG_TEACHER_REGISTER_SUCCESS));
    }

    @GetMapping("/me")
    @Operation(summary = "Lấy hồ sơ giáo viên hiện tại")
    public ResponseEntity<ApiResponse<TeacherResponse>> getCurrentTeacherProfile() {
        return ResponseEntity.ok(ApiResponse.success(teacherService.getCurrentTeacherProfile()));
    }

    @GetMapping("/{teacherId:[0-9]+}")
    @Operation(summary = "Lấy thông tin giáo viên theo ID")
    public ResponseEntity<ApiResponse<TeacherResponse>> getTeacherProfile(@PathVariable Integer teacherId) {
        return ResponseEntity.ok(ApiResponse.success(teacherService.getTeacherProfile(teacherId)));
    }

    @PutMapping("/{teacherId:[0-9]+}")
    @Operation(summary = "Cập nhật hồ sơ giáo viên")
    public ResponseEntity<ApiResponse<TeacherResponse>> updateTeacherProfile(
            @PathVariable Integer teacherId,
            @Valid @RequestBody TeacherProfileUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(teacherService.updateTeacherProfile(teacherId, request)));
    }

    @GetMapping("/courses")
    @Operation(summary = "Lấy danh sách khóa học của giáo viên hiện tại")
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> getTeacherCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(courseService.getTeacherCourses(page, size)));
    }

    @GetMapping("/courses/{courseId}/enrollments")
    @Operation(summary = "Lấy danh sách học viên đã đăng ký khóa học của giáo viên")
    public ResponseEntity<ApiResponse<PageResponse<EnrollmentResponse>>> getCourseEnrollments(
            @PathVariable Integer courseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(courseService.getCourseEnrollments(courseId, page, size)));
    }
}

