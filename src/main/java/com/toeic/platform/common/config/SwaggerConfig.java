package com.toeic.platform.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Lớp cấu hình tài liệu API tự động (Swagger / OpenAPI 3 Configuration).
 * Tích hợp sẵn cơ chế bảo mật JWT Bearer Token để kiểm thử API trực tiếp trên giao diện.
 *
 * @author YourName
 * @version 1.0
 */
@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // 1. Cấu hình thông tin chung của dự án TOEIC Web
                .info(new Info()
                        .title("TOEIC Learning Platform API API Documentation")
                        .version("1.0.0")
                        .description("Hệ thống danh sách các API phục vụ cho nền tảng học và luyện thi TOEIC trực tuyến.")
                        .contact(new Contact()
                                .name("Đội Ngũ Phát Triển")
                                .email("support@toeic-platform.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://springdoc.org")))

                // 2. Định nghĩa cơ chế xác thực JWT cho Swagger (Tạo nút Authorize hình ổ khóa)
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .in(SecurityScheme.In.HEADER)
                                .description("Nhập mã Access Token của bạn vào đây (Không cần gõ chữ Bearer)")))

                // 3. Áp dụng cấu hình bảo mật này cho TOÀN BỘ các API xuất hiện trên Swagger
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));
    }
}
