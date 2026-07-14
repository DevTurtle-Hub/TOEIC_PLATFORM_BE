package com.toeic.platform.common.utils;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Tiện ích xử lý ngày giờ (DateTime Utilities).
 * <p>
 * Dự án đang dùng cả 2 kiểu:
 * - {@link LocalDateTime} trong {@code BaseEntity} (createdAt, updatedAt)
 * - {@link OffsetDateTime} trong JWT, RefreshToken (expiryTime)
 * <p>
 * Lớp này chuẩn hóa việc convert giữa 2 kiểu và múi giờ,
 * tránh code lặp lại ở nhiều Service.
 */
public final class DateTimeUtil {

    public static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    public static final ZoneId UTC_ZONE = ZoneId.of("UTC");

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    public static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    private DateTimeUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // =========================================================================
    // LẤY GIỜ HIỆN TẠI
    // =========================================================================

    /**
     * Lấy thời điểm hiện tại theo múi giờ Việt Nam (Asia/Ho_Chi_Minh).
     */
    public static OffsetDateTime nowVietnam() {
        return OffsetDateTime.now(VIETNAM_ZONE);
    }

    /**
     * Lấy thời điểm hiện tại theo UTC.
     */
    public static OffsetDateTime nowUtc() {
        return OffsetDateTime.now(UTC_ZONE);
    }

    /**
     * Lấy LocalDateTime hiện tại theo múi giờ Việt Nam.
     * Dùng cho các trường hợp cần LocalDateTime (tương thích với BaseEntity).
     */
    public static LocalDateTime nowLocalVietnam() {
        return LocalDateTime.now(VIETNAM_ZONE);
    }

    // =========================================================================
    // CONVERT LocalDateTime ↔ OffsetDateTime
    // =========================================================================

    /**
     * Chuyển {@link LocalDateTime} sang {@link OffsetDateTime} theo múi giờ Việt Nam.
     * Dùng khi cần so sánh thời gian giữa BaseEntity (LocalDateTime) và token (OffsetDateTime).
     */
    public static OffsetDateTime toOffsetDateTime(LocalDateTime localDateTime) {
        if (localDateTime == null) return null;
        return localDateTime.atZone(VIETNAM_ZONE).toOffsetDateTime();
    }

    /**
     * Chuyển {@link OffsetDateTime} sang {@link LocalDateTime} theo múi giờ Việt Nam.
     */
    public static LocalDateTime toLocalDateTime(OffsetDateTime offsetDateTime) {
        if (offsetDateTime == null) return null;
        return offsetDateTime.atZoneSameInstant(VIETNAM_ZONE).toLocalDateTime();
    }

    // =========================================================================
    // FORMAT SANG CHUỖI
    // =========================================================================

    /**
     * Format {@link OffsetDateTime} sang chuỗi "dd/MM/yyyy HH:mm:ss" (múi giờ VN).
     * Thường dùng để ghi log.
     */
    public static String format(OffsetDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.atZoneSameInstant(VIETNAM_ZONE).format(DATETIME_FORMAT);
    }

    /**
     * Format {@link LocalDateTime} sang chuỗi "dd/MM/yyyy HH:mm:ss".
     */
    public static String format(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DATETIME_FORMAT);
    }

    /**
     * Format {@link OffsetDateTime} sang chuỗi ngày "dd/MM/yyyy" (múi giờ VN).
     */
    public static String formatDate(OffsetDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.atZoneSameInstant(VIETNAM_ZONE).format(DATE_FORMAT);
    }

    // =========================================================================
    // KIỂM TRA THỜI GIAN
    // =========================================================================

    /**
     * Kiểm tra xem một thời điểm đã qua (đã hết hạn) chưa.
     *
     * @param expiryTime Mốc thời gian hết hạn cần kiểm tra.
     * @return true nếu đã hết hạn.
     */
    public static boolean isExpired(OffsetDateTime expiryTime) {
        if (expiryTime == null) return true;
        return expiryTime.isBefore(nowVietnam());
    }

    /**
     * Kiểm tra xem tài khoản bị tạm khóa (suspend) có còn trong thời gian phạt không.
     *
     * @param suspendedUntil Mốc thời gian kết thúc lệnh phạt.
     * @return true nếu vẫn còn trong thời gian bị khóa.
     */
    public static boolean isSuspended(OffsetDateTime suspendedUntil) {
        if (suspendedUntil == null) return false;
        return suspendedUntil.isAfter(nowVietnam());
    }
}
