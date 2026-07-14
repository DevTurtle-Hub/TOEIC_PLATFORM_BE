package com.toeic.platform.common.utils;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.security.CustomUserDetails;
import com.toeic.platform.modules.auth.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Lớp tiện ích toàn cục xử lý thông tin bảo mật (Security Utilities).
 * Cung cấp các hàm static nhanh để trích xuất thông tin người dùng hiện tại từ Security Context.
 *
 * @author YourName
 * @version 1.0
 */
public final class SecurityUtil {

    private SecurityUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Lấy về đối tượng Authentication hiện tại của luồng request.
     */
    private static Optional<Authentication> getAuthentication() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication());
    }

    /**
     * Lấy ra đối tượng CustomUserDetails dạng Optional (An toàn, chống NullPointerException).
     */
    public static Optional<CustomUserDetails> getCurrentUserDetails() {
        return getAuthentication()
                .map(Authentication::getPrincipal)
                .filter(principal -> principal instanceof CustomUserDetails)
                .map(principal -> (CustomUserDetails) principal);
    }

    /**
     * Lấy nhanh ID của người dùng đang đăng nhập.
     * Thường dùng cho các API private bắt buộc phải đăng nhập.
     *
     * @return Integer userId.
     * @throws AppException (Mã lỗi: UNAUTHENTICATED) nếu người dùng chưa đăng nhập.
     */
    public static Integer getCurrentUserId() {
        return getCurrentUserDetails()
                .map(CustomUserDetails::getUserId)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
    }

    /**
     * Lấy nhanh Email (Username) của người dùng đang đăng nhập.
     *
     * @return String email.
     * @throws AppException (Mã lỗi: UNAUTHENTICATED) nếu người dùng chưa đăng nhập.
     */
    public static String getCurrentUserEmail() {
        return getCurrentUserDetails()
                .map(CustomUserDetails::getUsername)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
    }

    /**
     * Lấy về thực thể User gốc dưới Database của người dùng hiện tại.
     *
     * @return {@link User} thực thể dữ liệu.
     * @throws AppException (Mã lỗi: UNAUTHENTICATED) nếu người dùng chưa đăng nhập.
     */
    public static User getCurrentUserEntity() {
        return getCurrentUserDetails()
                .map(CustomUserDetails::getUser)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
    }

    /**
     * Kiểm tra xem hệ thống hiện tại có người dùng nào đang đăng nhập hay không.
     * Thường dùng cho các logic phân nhánh ở API Public (Ví dụ: Trang chủ hiện khóa học cho khách xem khác, cho học viên đã đăng nhập xem khác).
     *
     * @return true nếu đã đăng nhập, ngược lại trả về false.
     */
    public static boolean isAuthenticated() {
        return getCurrentUserDetails().isPresent();
    }

    public static void validateOwner(Integer ownerId) {
        if (ownerId == null) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }

        Integer currentUserId = getCurrentUserDetails()
                .map(CustomUserDetails::getUserId)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));

        if (!currentUserId.equals(ownerId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }
}
