package com.toeic.platform.modules.rabbitmq.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceEmailRequest {

    private String studentEmail;
    private String studentName;
    private String courseId;
    private String courseTitle;
    private BigDecimal price;
    private String teacherName;
    private String teacherEmail;
    private String transactionId;
}
