package com.toeic.platform.common.annotation;

import com.toeic.platform.modules.auth.repository.UserRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

public class UniqueEmailValidator implements ConstraintValidator<UniqueEmail, String> {
    @Autowired
    private UserRepository userRepository; // Inject repository để tương tác với Postgres

    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        if (email == null || email.trim().isEmpty()) {
            return true; // Để @NotBlank hoặc @NotNull xử lý nếu trường này bắt buộc
        }

        // Nếu tìm thấy email trong DB => Trả về false (Báo lỗi validate)
        return !userRepository.existsByEmail(email);
    }
}
