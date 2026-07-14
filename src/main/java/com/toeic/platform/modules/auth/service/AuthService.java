package com.toeic.platform.modules.auth.service;


import com.toeic.platform.modules.auth.dto.request.LoginRequest;
import com.toeic.platform.modules.auth.dto.request.ForgotPasswordRequest;
import com.toeic.platform.modules.auth.dto.request.LogoutRequest;
import com.toeic.platform.modules.auth.dto.request.RegisterRequest;
import com.toeic.platform.modules.auth.dto.request.ResetPasswordRequest;
import com.toeic.platform.modules.auth.dto.request.TokenRefreshRequest;
import com.toeic.platform.modules.auth.dto.request.VerifyEmailRequest;
import com.toeic.platform.modules.auth.dto.response.AuthResponse;
import com.toeic.platform.modules.auth.dto.response.AuthTokenResponse;
import com.toeic.platform.modules.auth.dto.response.TokenRefreshResponse;
import com.toeic.platform.modules.auth.dto.response.UserProfileResponse;

/**
 * Giao diện định nghĩa các nghiệp vụ xác thực hệ thống (Authentication Service Interface).
 *
 * @author YourName
 * @version 1.0
 */
public interface AuthService {

    public void register(RegisterRequest request);

    public AuthResponse login(LoginRequest request);

    void logout(LogoutRequest request, String authorizationHeader);

    UserProfileResponse getMe();

    /**
     * Thực hiện gia hạn Access Token mới bằng Refresh Token lưu dưới Database.
     *
     * @param request Chứa chuỗi mã Refresh Token từ Client gửi lên.
     * @return Chuỗi mã Access Token mới tinh dùng để truy cập API Private.
     */
    TokenRefreshResponse refreshToken(TokenRefreshRequest request);

    AuthTokenResponse forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    AuthTokenResponse createEmailVerificationToken();

    void verifyEmail(VerifyEmailRequest request);
}
