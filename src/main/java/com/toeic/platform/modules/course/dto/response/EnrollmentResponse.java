package com.toeic.platform.modules.course.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentResponse {
    private Integer enrollmentId;
    private Integer courseId;
    private Integer userId;
    private String email;
    private String fullName;
    private OffsetDateTime joinedAt;
    private Integer progress;
}
