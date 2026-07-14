package com.toeic.platform.common.config;

import com.toeic.platform.common.security.CustomUserDetails;
import com.toeic.platform.modules.auth.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Lớp cấu hình hạ tầng ứng dụng và bảo mật (Application Infrastructure Configuration).
 * Định nghĩa các Bean cốt lõi phục vụ cho việc xác thực tài khoản từ Cơ sở dữ liệu PostgreSQL.
 *
 * @author YourName
 * @version 1.0
 */
@Configuration
public class ApplicationConfig {

    /**
     * Định nghĩa cách Spring Security tìm kiếm thông tin người dùng từ Database.
     * Chuyển đổi email đăng nhập thành đối tượng UserDetails (đã được map qua Entity User của bạn).
     *
     * @return {@link UserDetailsService} thực thi qua biểu thức Lambda.
     */
    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return username -> userRepository.findByEmail(username)
                .map(CustomUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
    }

    /**
     * Bean xử lý so khớp và xác thực thông tin tài khoản (Authentication Provider).
     * Sử dụng mô hình mẫu DaoAuthenticationProvider (Data Access Object).
     */
    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);

        return authProvider;
    }

    /**
     * Định nghĩa công cụ mã hóa mật khẩu toàn cục của hệ thống.
     * Sử dụng thuật toán BCrypt cường độ mạnh giúp băm mật khẩu an toàn trước hacker.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Bean quản lý luồng xác thực (Authentication Manager).
     * Thành phần này cực kỳ quan trọng, sẽ được gọi trực tiếp ở lớp AuthServiceImpl sau này
     * để thực hiện lệnh đăng nhập: `authenticationManager.authenticate(...)`.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
