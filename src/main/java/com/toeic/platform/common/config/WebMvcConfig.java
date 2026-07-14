package com.toeic.platform.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.beans.factory.annotation.Value;

/**
 * Cấu hình hệ thống tầng Web (MVC Configuration).
 * Chịu trách nhiệm thiết lập quyền truy cập liên miền (CORS) cho phép Frontend tương tác với API.
 *
 * @author YourName
 * @version 1.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**") // Áp dụng cho toàn bộ các API Endpoints của hệ thống
                .allowedOrigins("http://localhost:3000", "http://localhost:5173") // Điền URL của trang React/Vue Frontend vào đây
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS") // Các phương thức HTTP được phép
                .allowedHeaders("*") // Cho phép truyền mọi Header (bao gồm cả Authorization Token)
                .exposedHeaders("Authorization") // Cho phép Frontend đọc được trường Authorization trong Header phản hồi
                .allowCredentials(true) // Cho phép truyền Cookie / Session nếu cần
                .maxAge(3600); // Lưu bộ nhớ đệm CORS trong 1 tiếng để tối ưu hiệu năng
    }

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absolutePath = "file:" + System.getProperty("user.dir") + "/" + uploadDir + "/";
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(absolutePath);
    }
}

