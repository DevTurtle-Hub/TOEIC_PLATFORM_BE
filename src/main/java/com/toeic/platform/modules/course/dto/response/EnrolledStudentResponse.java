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
public class EnrolledStudentResponse {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String avatar;
    private OffsetDateTime joinedAt;
    private Integer progress;
    private Boolean online;
}
