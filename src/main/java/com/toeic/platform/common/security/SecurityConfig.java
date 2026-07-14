package com.toeic.platform.common.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.util.UriComponentsBuilder;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * Lớp cấu hình bảo mật trung tâm cho hệ thống TOEIC Web (Spring Security 6.x Configuration).
 * Quản lý chính sách phân quyền API, cơ chế Stateless Session và thiết lập luồng Filter kiểm tra JWT.
 *
 * @author VanQuy
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Kích hoạt phân quyền chi tiết tại method bằng annotation @PreAuthorize
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider; // Sẽ cấu hình bean này ở tầng Auth module
    private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;

    @Value("${app.oauth2.authorized-redirect-uri}")
    private String oAuth2AuthorizedRedirectUri;

    /**
     * Cấu hình chuỗi các bộ lọc bảo mật (Security Filter Chain).
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Tắt cơ chế chống giả mạo request CSRF vì hệ thống của chúng ta chạy Stateless API (dùng JWT token)
                .csrf(AbstractHttpConfigurer::disable)
                .cors(withDefaults())
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // 2. Cấu hình phân quyền đường dẫn API (Route Authorization)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/uploads/**").hasAnyRole("TEACHER", "ADMIN")
                        // ⚠️ ALLOW ALL FOR TESTING - Các API còn lại tạm cho phép truy cập không cần authentication
                        // TODO: Sửa lại phân quyền sau khi test xong!
                        .anyRequest().permitAll()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED)
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendError(HttpServletResponse.SC_FORBIDDEN)
                        )
                )

                // 3. Thiết lập chính sách quản lý Session là STATELESS (Không lưu trạng thái phiên làm việc trên Server RAM)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )

                // 4. Khai báo Authentication Provider xử lý so khớp thông tin đăng nhập
                .authenticationProvider(authenticationProvider)

                .oauth2Login(oauth2 -> oauth2
                        .successHandler(oAuth2AuthenticationSuccessHandler)
                        .failureHandler((request, response, exception) -> {
                            String targetUrl = UriComponentsBuilder
                                    .fromUriString(oAuth2AuthorizedRedirectUri)
                                    .queryParam("error", "oauth2_login_failed")
                                    .build()
                                    .encode()
                                    .toUriString();
                            response.sendRedirect(targetUrl);
                        })
                )

                // 5. CHÈN BỘ LỌC JWT VÀO LUỒNG: Bắt buộc phải chạy bộ lọc kiểm tra JWT của chúng ta
                // TRƯỚC bộ lọc xác thực username/password mặc định của Spring Security.
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
