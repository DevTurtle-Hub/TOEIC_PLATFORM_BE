package com.toeic.platform.modules.course.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.modules.course.dto.response.TopicResponse;
import com.toeic.platform.modules.course.service.CourseService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
@Tag(name = "Topic", description = "APIs xem dữ liệu học theo topic")
public class TopicController {

    private final CourseService courseService;

    @GetMapping("/{topicId}")
    public ResponseEntity<ApiResponse<TopicResponse>> getTopicDetail(@PathVariable String topicId) {
        return ResponseEntity.ok(ApiResponse.success(courseService.getTopicDetail(topicId)));
    }
}
