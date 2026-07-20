package com.toeic.platform.modules.rabbitmq.dto.request;

import com.toeic.platform.modules.rabbitmq.enumeration.CourseEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseEventRequest {

    @Builder.Default
    private String eventId = UUID.randomUUID().toString();

    private CourseEventType type;
    private Integer courseId;
    private String courseTitle;
    private BigDecimal price;
    private String teacherName;
    private String teacherEmail;
    private String studentName;
    private String studentEmail;
    private String transactionId;

    @Builder.Default
    private Instant occurredAt = Instant.now();
}
