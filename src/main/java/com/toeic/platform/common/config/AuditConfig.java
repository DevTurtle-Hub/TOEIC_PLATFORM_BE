package com.toeic.platform.common.config;

import com.toeic.platform.common.security.CustomUserDetails;

import com.toeic.platform.common.utils.SecurityUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AuditConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        // Sử dụng SecurityUtil để lấy email đang đăng nhập, nếu trống (chưa login) thì tự động điền "SYSTEM"
        return () -> Optional.of(SecurityUtil.getCurrentUserDetails()
                .map(CustomUserDetails::getUsername)
                .orElse("SYSTEM"));
    }
}