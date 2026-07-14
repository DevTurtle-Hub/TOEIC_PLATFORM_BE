package com.toeic.platform.common.security;

import com.toeic.platform.modules.auth.constant.AuthConstant;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Bộ lọc kiểm tra mã JWT nằm trong Header của mỗi HTTP Request gửi lên hệ thống.
 * Nếu hợp lệ, hệ thống sẽ tự động xác thực và cấp quyền cho luồng xử lý tiếp theo.
 *
 * @author YourName
 * @version 1.0
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService; // Sẽ được cấu hình triển khai ở module Auth/User sau này

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Trích xuất thuộc tính Authorization từ Header của Request
        final String authHeader = request.getHeader(AuthConstant.Token.HEADER_AUTHORIZATION);
        final String jwt;
        final String userEmail;

        // Nếu Header trống hoặc không bắt đầu bằng tiền tố "Bearer ", bỏ qua bộ lọc này (chuyển sang filter tiếp theo)
        if (authHeader == null || !authHeader.startsWith(AuthConstant.Token.BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Cắt chuỗi để lấy mã JWT thực tế (bỏ đi chữ "Bearer ")
        jwt = authHeader.substring(AuthConstant.Token.BEARER_PREFIX.length());

        // Kiểm tra JWT ID (jti) có trong blacklist không
        String jwtId;
        try {
            jwtId = jwtService.extractClaim(jwt, claims -> claims.getId());
        } catch (Exception e) {
            filterChain.doFilter(request, response);
            return;
        }

        if (jwtId != null && jwtService.isTokenBlacklisted(jwtId)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Giải mã lấy email
        userEmail = jwtService.extractUsername(jwt);

        // 3. Nếu lấy được Email và tài khoản này chưa được nạp vào SecurityContext của luồng hiện tại
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Tìm thông tin tài khoản chi tiết dưới Database thông qua UserDetailsService
            CustomUserDetails userDetails;
            try {
                userDetails = (CustomUserDetails) this.userDetailsService.loadUserByUsername(userEmail);
            } catch (UsernameNotFoundException e) {
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            // Nếu mã Token hoàn toàn trùng khớp và hợp lệ
            if (jwtService.isTokenValid(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities() // Nạp danh sách quyền (ROLE_USER, ROLE_ADMIN...)
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // NẠP VÀO CONTEXT HỆ THỐNG: Kể từ dòng này, người dùng chính thức được tính là ĐÃ ĐĂNG NHẬP
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Chuyển giao request sang cho Filter tiếp theo xử lý
        filterChain.doFilter(request, response);
    }
}
