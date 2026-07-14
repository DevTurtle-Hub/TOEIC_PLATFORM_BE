package com.toeic.platform.common.utils;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tiện ích tạo Slug chuẩn SEO từ chuỗi tiếng Việt hoặc tiếng Anh (Slug Utilities).
 * <p>
 * Slug là chuỗi URL-friendly, ví dụ:
 * <pre>
 *   "Khóa học TOEIC 2024 dành cho người mới bắt đầu"
 *   → "khoa-hoc-toeic-2024-danh-cho-nguoi-moi-bat-dau"
 * </pre>
 * <p>
 * Dùng để tạo URL đẹp cho Course, Blog, Vocabulary...
 * và hỗ trợ tìm kiếm không phân biệt dấu (accent-insensitive search).
 */
public final class SlugUtil {

    private static final Pattern NON_ASCII_PATTERN = Pattern.compile("[^\\p{ASCII}]");
    private static final Pattern NON_ALPHANUM_PATTERN = Pattern.compile("[^a-z0-9\\s-]");
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("[\\s]+");
    private static final Pattern DASH_PATTERN = Pattern.compile("-{2,}");

    private SlugUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Tạo slug chuẩn SEO từ bất kỳ chuỗi nào, kể cả tiếng Việt có dấu.
     * <p>
     * Quy trình xử lý:
     * 1. Normalize Unicode → tách dấu ra khỏi chữ cái gốc
     * 2. Xóa toàn bộ ký tự không phải ASCII
     * 3. Chuyển về chữ thường
     * 4. Xóa ký tự đặc biệt, giữ lại chữ cái, số và khoảng trắng
     * 5. Thay khoảng trắng bằng dấu gạch ngang
     * 6. Xóa dấu gạch ngang thừa ở đầu/cuối
     *
     * @param input Chuỗi đầu vào (tên khóa học, tiêu đề, ...).
     * @return Chuỗi slug URL-safe, ví dụ: "khoa-hoc-toeic-2024".
     */
    public static String toSlug(String input) {
        if (input == null || input.isBlank()) return "";

        // Bước 1: Normalize NFD — tách dấu thanh ra khỏi chữ cái (â → a + combining circumflex)
        String normalized = Normalizer.normalize(input.trim(), Normalizer.Form.NFD);

        // Bước 2: Xóa toàn bộ ký tự không phải ASCII (dấu tiếng Việt, ký tự đặc biệt)
        String asciiOnly = NON_ASCII_PATTERN.matcher(normalized).replaceAll("");

        // Bước 3: Chuyển về chữ thường (Locale.ENGLISH để tránh lỗi locale Thổ Nhĩ Kỳ với chữ 'I')
        String lower = asciiOnly.toLowerCase(Locale.ENGLISH);

        // Bước 4: Xóa ký tự đặc biệt, chỉ giữ lại a-z, 0-9, space, dash
        String alphaNumOnly = NON_ALPHANUM_PATTERN.matcher(lower).replaceAll("");

        // Bước 5: Gộp nhiều khoảng trắng thành 1, thay bằng dash
        String slug = WHITESPACE_PATTERN.matcher(alphaNumOnly.trim()).replaceAll("-");

        // Bước 6: Gộp nhiều dash liên tiếp thành 1
        slug = DASH_PATTERN.matcher(slug).replaceAll("-");

        return slug;
    }

    /**
     * Tạo slug duy nhất bằng cách thêm hậu tố số vào sau.
     * Dùng khi cần đảm bảo không trùng slug trong DB.
     * <p>
     * Ví dụ: "khoa-hoc-toeic" đã tồn tại → trả về "khoa-hoc-toeic-2"
     *
     * @param baseSlug Slug gốc đã được tạo bằng {@link #toSlug(String)}.
     * @param suffix   Số thứ tự hậu tố (thường bắt đầu từ 2).
     * @return Slug có hậu tố, ví dụ: "khoa-hoc-toeic-2".
     */
    public static String toSlugWithSuffix(String baseSlug, int suffix) {
        return baseSlug + "-" + suffix;
    }

    /**
     * Chuẩn hóa chuỗi tìm kiếm: bỏ dấu + lowercase.
     * Dùng để hỗ trợ tìm kiếm không phân biệt dấu (accent-insensitive search).
     * <p>
     * Ví dụ: "Tiếng Anh" → "tieng anh" → có thể so sánh với slug hoặc dùng LIKE query.
     *
     * @param keyword Từ khóa tìm kiếm đầu vào từ client.
     * @return Chuỗi đã bỏ dấu, lowercase, chuẩn cho tìm kiếm.
     */
    public static String normalizeForSearch(String keyword) {
        if (keyword == null || keyword.isBlank()) return "";
        String normalized = Normalizer.normalize(keyword.trim(), Normalizer.Form.NFD);
        String asciiOnly = NON_ASCII_PATTERN.matcher(normalized).replaceAll("");
        return WHITESPACE_PATTERN.matcher(asciiOnly.toLowerCase(Locale.ENGLISH).trim()).replaceAll(" ");
    }
}
