package com.toeic.platform.modules.auth.constant;

public final class AuthConstant {

    /**
     * Chặn khởi tạo đối tượng vì đây là lớp tiện ích chứa hằng số tĩnh.
     */
    private AuthConstant() {
        throw new UnsupportedOperationException("This is a constant class and cannot be instantiated");
    }

    /**
     * Nhóm các hằng số cấu hình Token hệ thống.
     */
    public static final class Token {
        /**
         * Tiền tố bắt buộc nằm trong thuộc tính Authorization tại Header của HTTP Request.
         */
        public static final String BEARER_PREFIX = "Bearer ";

        /**
         * Tên của thuộc tính chứa Access Token trong Header.
         */
        public static final String HEADER_AUTHORIZATION = "Authorization";

        /**
         * Thời gian hết hạn mặc định của Access Token (Ví dụ: 15 phút, tính bằng mili-giây).
         */
        public static final long ACCESS_TOKEN_EXPIRY = 15 * 60 * 1000L;

        /**
         * Thời gian hết hạn mặc định của Refresh Token (Ví dụ: 7 ngày, tính bằng mili-giây).
         */
        public static final long REFRESH_TOKEN_EXPIRY = 7 * 24 * 60 * 60 * 1000L;

        /**
         * Thời gian hết hạn của mã Token Quên mật khẩu gửi qua Email (Ví dụ: 10 phút, tính bằng phút).
         */
        public static final long PASSWORD_RESET_TOKEN_EXPIRY_MINUTES = 10;
    }

    /**
     * Nhóm các thông điệp thông báo phản hồi (Messages) trả về cho Frontend.
     */
    public static final class Message {
        public static final String LOGIN_SUCCESS = "Login successfully.";
        public static final String REGISTER_SUCCESS = "Registration successfully completed. Please check your email to activate account.";
        public static final String LOGOUT_SUCCESS = "Logout successfully.";
        public static final String REFRESH_TOKEN_SUCCESS = "Token refreshed successfully.";
        public static final String PASSWORD_RESET_REQUEST_SUCCESS = "Password reset link has been sent to your email.";
        public static final String PASSWORD_RESET_SUCCESS = "Password has been reset successfully.";
        public static final String ACCOUNT_ACTIVATED = "Your account has been activated successfully.";
    }

    /**
     * Nhóm các biểu thức chính quy (Regex) dùng để Validate định dạng đầu vào nghiệp vụ Auth.
     */
    public static final class Regex {
        /**
         * Định dạng mật khẩu bảo mật cao:
         * Ít nhất 8 ký tự, bao gồm ít nhất 1 chữ hoa, 1 chữ thường, 1 chữ số và 1 ký tự đặc biệt.
         */
        public static final String STRICT_PASSWORD = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z]\\d[@$!%*?&]{8,}$";

        /**
         * Định dạng số điện thoại chuẩn Việt Nam (Bắt đầu bằng 0 hoặc +84, theo sau là 9 chữ số).
         */
        public static final String VIETNAM_PHONE = "^(0|\\+84)(\\s|\\.)?((3[2-9])|(5[689])|(7[06-9])|(8[1-689])|(9[0-46-9]))(\\d)(\\s|\\.)?(\\d{3})(\\s|\\.)?(\\d{3})$";
    }
}
