package com.toeic.platform.common.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = UniqueEmailValidator.class) // Liên kết với lớp xử lý logic
@Target({ElementType.FIELD}) // Áp dụng trên cấp độ thuộc tính (Field)
@Retention(RetentionPolicy.RUNTIME) // Hoạt động trong quá trình ứng dụng chạy
public @interface UniqueEmail {
    // Key lỗi sẽ được GlobalExceptionHandler bắt và ánh xạ sang ErrorCode
    String message() default "USER_EXISTED";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
