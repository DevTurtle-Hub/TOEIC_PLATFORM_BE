package com.toeic.platform.common.config;

import com.toeic.platform.modules.auth.entity.User; // Đường dẫn tới Entity User của bạn
import com.toeic.platform.modules.auth.enumeration.AccountStatus;
import com.toeic.platform.modules.auth.enumeration.AuthProvider;
import com.toeic.platform.modules.auth.enumeration.UserRole;
import com.toeic.platform.modules.auth.repository.UserRepository; // Đường dẫn tới UserRepository của bạn
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Bean
    public CommandLineRunner initializeAdminData() {
        return args -> {
            if (!userRepository.existsByEmail(adminEmail)) {
                log.info("=== Đang khởi tạo tài khoản ADMIN mặc định cho hệ thống ===");

                User admin = new User();
                admin.setEmail(adminEmail);
                admin.setFullName("System Administrator");
                admin.setPasswordHash(passwordEncoder.encode(adminPassword));
                admin.setRole(UserRole.ADMIN);
                admin.setStatus(AccountStatus.ACTIVE);
                admin.setProvider(AuthProvider.LOCAL);

                userRepository.save(admin);
                log.info("=== Khởi tạo tài khoản ADMIN thành công! ===");
                log.info("Tài khoản: {}", adminEmail);
            } else {
                log.info("Tài khoản ADMIN đã tồn tại dưới Database. Bỏ qua bước khởi tạo data.");
            }
        };
    }
}
