package com.toeic.platform.common.utils;

/**
 * Tiện ích xử lý chuỗi văn bản (String Utilities).
 * <p>
 * Cung cấp các hàm chuẩn hóa và kiểm tra chuỗi được dùng lặp đi lặp lại
 * trong các tầng Service và Validation của hệ thống.
 * <p>
 * Các hàm ở đây bổ sung cho những gì Apache Commons Lang và Guava chưa có trong project.
 */
public final class StringUtil {

    private StringUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // =========================================================================
    // KIỂM TRA NULL / BLANK
    // =========================================================================

    /**
     * Kiểm tra chuỗi null hoặc rỗng hoặc toàn khoảng trắng.
     * Tương đương với Apache Commons {@code StringUtils.isBlank()}.
     */
    public static boolean isBlank(String str) {
        return str == null || str.isBlank();
    }

    /**
     * Kiểm tra chuỗi có nội dung thực sự (không null, không blank).
     */
    public static boolean hasText(String str) {
        return !isBlank(str);
    }

    // =========================================================================
    // CHUẨN HÓA ĐẦU VÀO
    // =========================================================================

    /**
     * Chuẩn hóa họ và tên người dùng:
     * - Trim khoảng trắng đầu/cuối
     * - Gộp nhiều khoảng trắng giữa các từ thành 1
     * - Viết hoa chữ cái đầu mỗi từ (Title Case)
     * <p>
     * Ví dụ: "  nguyễn   văn   AN  " → "Nguyễn Văn AN"
     *
     * @param name Tên đầu vào từ form đăng ký.
     * @return Tên đã chuẩn hóa, hoặc chuỗi rỗng nếu input null/blank.
     */
    public static String normalizeName(String name) {
        if (isBlank(name)) return "";

        // Trim + gộp khoảng trắng thừa
        String trimmed = name.trim().replaceAll("\\s+", " ");

        // Title Case từng từ
        String[] words = trimmed.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (result.length() > 0) result.append(" ");
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)));
                result.append(word.substring(1));
            }
        }
        return result.toString();
    }

    /**
     * Chuẩn hóa email: trim + lowercase.
     * Đảm bảo "  User@Gmail.COM  " → "user@gmail.com" trước khi lưu vào DB.
     *
     * @param email Email đầu vào.
     * @return Email đã chuẩn hóa, hoặc chuỗi rỗng nếu null.
     */
    public static String normalizeEmail(String email) {
        if (isBlank(email)) return "";
        return email.trim().toLowerCase();
    }

    /**
     * Cắt ngắn một chuỗi dài về đúng maxLength và thêm "..." vào cuối nếu bị cắt.
     * Thường dùng để tạo preview/excerpt cho description, bio.
     * <p>
     * Ví dụ: truncate("Hello World", 8) → "Hello..."
     *
     * @param text      Chuỗi gốc.
     * @param maxLength Độ dài tối đa cho phép.
     * @return Chuỗi đã cắt (nếu cần), hoặc chuỗi gốc nếu đủ ngắn.
     */
    public static String truncate(String text, int maxLength) {
        if (isBlank(text)) return "";
        if (maxLength <= 3) return text.substring(0, Math.min(text.length(), maxLength));
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    /**
     * Ẩn một phần email để bảo vệ thông tin cá nhân trong log/response.
     * <p>
     * Ví dụ: "vanquy@gmail.com" → "v*****y@gmail.com"
     *
     * @param email Email đầy đủ.
     * @return Email đã che khuất, hoặc email gốc nếu không đúng định dạng.
     */
    public static String maskEmail(String email) {
        if (isBlank(email) || !email.contains("@")) return email;

        String[] parts = email.split("@", 2);
        String localPart = parts[0];
        String domain = parts[1];

        if (localPart.length() <= 2) {
            return localPart + "@" + domain;
        }

        String masked = localPart.charAt(0)
                + "*".repeat(localPart.length() - 2)
                + localPart.charAt(localPart.length() - 1);

        return masked + "@" + domain;
    }

    /**
     * Ẩn số điện thoại để bảo vệ thông tin cá nhân trong log/response.
     * <p>
     * Ví dụ: "0987654321" → "098*****321"
     *
     * @param phoneNumber Số điện thoại đầy đủ.
     * @return Số điện thoại đã ẩn phần giữa.
     */
    public static String maskPhoneNumber(String phoneNumber) {
        if (isBlank(phoneNumber) || phoneNumber.length() < 6) return phoneNumber;

        int visibleStart = 3;
        int visibleEnd = 3;
        int maskedLength = phoneNumber.length() - visibleStart - visibleEnd;

        if (maskedLength <= 0) return phoneNumber;

        return phoneNumber.substring(0, visibleStart)
                + "*".repeat(maskedLength)
                + phoneNumber.substring(phoneNumber.length() - visibleEnd);
    }
}
