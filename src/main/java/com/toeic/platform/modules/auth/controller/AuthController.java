package com.toeic.platform.modules.auth.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.modules.auth.constant.AuthConstant;
import com.toeic.platform.modules.auth.dto.request.ForgotPasswordRequest;
import com.toeic.platform.modules.auth.dto.request.LoginRequest;
import com.toeic.platform.modules.auth.dto.request.LogoutRequest;
import com.toeic.platform.modules.auth.dto.request.RegisterRequest;
import com.toeic.platform.modules.auth.dto.request.ResetPasswordRequest;
import com.toeic.platform.modules.auth.dto.request.TokenRefreshRequest;
import com.toeic.platform.modules.auth.dto.request.VerifyEmailRequest;
import com.toeic.platform.modules.auth.dto.response.AuthResponse;
import com.toeic.platform.modules.auth.dto.response.AuthTokenResponse;
import com.toeic.platform.modules.auth.dto.response.TokenRefreshResponse;
import com.toeic.platform.modules.auth.dto.response.UserProfileResponse;
import com.toeic.platform.modules.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Cổng điều hướng xử lý các API liên quan đến Xác thực và Cấp phát Token (Authentication Controller).
 * Tất cả các API trong này đều được cấu hình mở khóa (permitAll) trong SecurityConfig.
 *
 * @author VanQuy
 * @version 1.0
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Đăng ký tài khoản học viên mới")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.successMessage("Đăng ký tài khoản thành công!"));
    }

    @PostMapping("/login")
    @Operation(summary = "Đăng nhập hệ thống")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);

        // DÙNG HÀM SẴN: Custom lại câu thông báo và truyền kèm cục AuthResponse (Token, Email, Name)
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập hệ thống thành công!", response));
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Gia hạn phiên làm việc (Cấp mới Access Token)")
    public ResponseEntity<ApiResponse<TokenRefreshResponse>> refreshToken(@Valid @RequestBody TokenRefreshRequest request) {
        TokenRefreshResponse response = authService.refreshToken(request);

        // DÙNG HÀM SẴN: Trả về kết quả gia hạn với message mặc định là "Success"
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/logout")
    @Operation(summary = "Đăng xuất hệ thống")
    public ResponseEntity<ApiResponse<String>> logout(
            @Valid @RequestBody LogoutRequest request,
            @RequestHeader(value = AuthConstant.Token.HEADER_AUTHORIZATION, required = false) String authorizationHeader
    ) {
        authService.logout(request, authorizationHeader);
        return ResponseEntity.ok(ApiResponse.successMessage(AuthConstant.Message.LOGOUT_SUCCESS));
    }

    @GetMapping("/me")
    @Operation(summary = "Lấy thông tin người dùng hiện tại")
    public ResponseEntity<ApiResponse<UserProfileResponse>> me() {
        return ResponseEntity.ok(ApiResponse.success(authService.getMe()));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Tạo token quên mật khẩu và gửi email reset")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        AuthTokenResponse response = authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.success(AuthConstant.Message.PASSWORD_RESET_REQUEST_SUCCESS, response));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Đặt lại mật khẩu bằng reset token")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.successMessage(AuthConstant.Message.PASSWORD_RESET_SUCCESS));
    }

    @PostMapping("/email-verification-token")
    @Operation(summary = "Tạo token xác thực email cho người dùng hiện tại")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> createEmailVerificationToken() {
        AuthTokenResponse response = authService.createEmailVerificationToken();
        return ResponseEntity.ok(ApiResponse.success("Email verification token has been sent.", response));
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Xác thực email bằng token")
    public ResponseEntity<ApiResponse<String>> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request
    ) {
        authService.verifyEmail(request);
        return ResponseEntity.ok(ApiResponse.successMessage(AuthConstant.Message.ACCOUNT_ACTIVATED));
    }
}

