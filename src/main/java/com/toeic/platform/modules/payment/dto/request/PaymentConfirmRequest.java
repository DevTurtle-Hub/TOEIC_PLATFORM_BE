package com.toeic.platform.modules.payment.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class PaymentConfirmRequest {

    @NotBlank(message = "Student email is required.")
    @Email(message = "Student email is invalid.")
    private String studentEmail;

    @NotBlank(message = "Student name is required.")
    @Size(max = 100, message = "Student name must not exceed 100 characters.")
    private String studentName;

    @NotBlank(message = "Course id is required.")
    @Size(max = 100, message = "Course id must not exceed 100 characters.")
    private String courseId;

    @NotBlank(message = "Course title is required.")
    @Size(max = 255, message = "Course title must not exceed 255 characters.")
    private String courseTitle;

    @NotNull(message = "Price is required.")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0.")
    private BigDecimal price;

    @NotBlank(message = "Teacher name is required.")
    @Size(max = 100, message = "Teacher name must not exceed 100 characters.")
    private String teacherName;

    @NotBlank(message = "Teacher email is required.")
    @Email(message = "Teacher email is invalid.")
    private String teacherEmail;

    @NotBlank(message = "Transaction id is required.")
    @Size(max = 100, message = "Transaction id must not exceed 100 characters.")
    private String transactionId;
}
