package com.toeic.platform.common.enumeration;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/**
 * Định nghĩa danh sách các mã lỗi nghiệp vụ (Business Error Codes) toàn cục cho hệ thống TOEIC Web.
 * <p>
 * Mỗi phần tử Enum đại diện cho một kịch bản lỗi cụ thể, bao gồm mã lỗi nội bộ (code),
 * thông điệp mô tả chi tiết bằng tiếng Anh (message) và mã trạng thái HTTP tương ứng (statusCode).
 * </p>
 * * @author YourName
 *
 * @version 1.0
 */
public enum ErrorCode {
    /**
     * Lỗi hệ thống không xác định (Fallback Exception).
     * Xảy ra khi có ngoại lệ Runtime nằm ngoài tầm kiểm soát của code nghiệp vụ.
     */
    UNCATEGORIZED_EXCEPTION("9999", "Uncategorized error.", HttpStatus.INTERNAL_SERVER_ERROR),
    /**
     * Mã khóa lỗi không hợp lệ.
     * Sử dụng làm mặc định khi bộ cấu hình Validation không tìm thấy Enum Key tương ứng với lỗi Validation.
     */
    INVALID_KEY("1001", "Uncategorized error key.", HttpStatus.BAD_REQUEST),
    /**
     * Lỗi xảy ra khi đăng ký tài khoản với Email hoặc Số điện thoại đã tồn tại trên hệ thống.
     */
    USER_EXISTED("1002", "User already exists.", HttpStatus.BAD_REQUEST),
    /**
     * Lỗi dữ liệu đầu vào khi tên đăng nhập không đạt độ dài tối thiểu (ít nhất 3 ký tự).
     */
    USERNAME_INVALID("1003", "Username must be at least 3 characters.", HttpStatus.BAD_REQUEST),
    /**
     * Lỗi dữ liệu đầu vào khi mật khẩu không đạt yêu cầu bảo mật độ dài (ít nhất 8 ký tự).
     */
    INVALID_PASSWORD("1004", "Password must be at least 8 characters.", HttpStatus.BAD_REQUEST),
    /**
     * Lỗi xác thực. Người dùng chưa đăng nhập hoặc Token JWT truyền lên không hợp lệ/hết hạn.
     */
    UNAUTHENTICATED("1005", "Unauthenticated.", HttpStatus.UNAUTHORIZED),
    /**
     * Lỗi phân quyền. Người dùng đã đăng nhập thành công nhưng không có quyền truy cập vào tài nguyên này (Ví dụ: USER vào route ADMIN).
     */
    UNAUTHORIZED("1006", "You do not have permission.", HttpStatus.FORBIDDEN),
    /**
     * Không tìm thấy tài nguyên yêu cầu trong Cơ sở dữ liệu (Ví dụ: Không tìm thấy User, Bài thi, Khóa học...).
     */
    USER_NOT_FOUND("1007", "Resource not found.", HttpStatus.NOT_FOUND),
    INVALID_TOKEN("1008", "Token is invalid or expired.", HttpStatus.BAD_REQUEST),
    ACCOUNT_NOT_ACTIVE("1009", "Account is not active.", HttpStatus.FORBIDDEN),

    COURSE_NOT_FOUND("2001", "Course not found.", HttpStatus.NOT_FOUND),
    COURSE_ALREADY_PUBLISHED("2002", "Course is already published and cannot be edited.", HttpStatus.BAD_REQUEST),
    COURSE_NOT_APPROVED("2003", "Course has not been approved by admin yet.", HttpStatus.FORBIDDEN),
    COURSE_PRICE_INVALID("2004", "Paid course price must be greater than 0.", HttpStatus.BAD_REQUEST),
    SECTION_NOT_FOUND("2005", "Course section not found.", HttpStatus.NOT_FOUND),
    TOPIC_NOT_FOUND("2006", "Course topic not found.", HttpStatus.NOT_FOUND),

    UNSUPPORTED_TOPIC_TYPE("2007", "Unsupported topic type.", HttpStatus.BAD_REQUEST),
    TOPIC_TYPE_MISMATCH("2008", "Topic type does not match the expected type for this operation.", HttpStatus.BAD_REQUEST),

    LESSON_NOT_FOUND("2009", "Lesson not found.", HttpStatus.NOT_FOUND),
    EXAM_NOT_FOUND("2010", "Exam not found.", HttpStatus.NOT_FOUND),
    COURSE_CONTENT_INVALID("2011", "Course content is invalid.", HttpStatus.BAD_REQUEST),
    EXAM_INVALID("2012", "Exam is invalid.", HttpStatus.BAD_REQUEST),

    INVALID_FILE_FORMAT("3001", "Invalid or empty Excel file format.", HttpStatus.BAD_REQUEST),
    UNSUPPORTED_EXCEL_TEMPLATE("3002", "Excel template is not supported or unrecognized.", HttpStatus.BAD_REQUEST),
    FILE_IMPORT_ERROR("3003", "An error occurred while processing the import file.", HttpStatus.INTERNAL_SERVER_ERROR),
    FEATURE_NOT_IMPLEMENTED("3004", "This feature is not yet implemented.", HttpStatus.NOT_IMPLEMENTED),
    IMPORT_ROW_INVALID_WORD("3005", "Import row is missing required field: word.", HttpStatus.BAD_REQUEST),
    IMPORT_ROW_INVALID_MEANING("3006", "Import row is missing required field: meaning.", HttpStatus.BAD_REQUEST),
    FILE_UPLOAD_ERROR("3007", "An error occurred while uploading the file.", HttpStatus.INTERNAL_SERVER_ERROR),
    IMPORT_ROW_INVALID("3008", "Import row is invalid.", HttpStatus.BAD_REQUEST),
    COURSE_IMPORT_EMPTY("3009", "Import file has no data rows.", HttpStatus.BAD_REQUEST),
    UNSUPPORTED_UPLOAD_FILE_TYPE("3010", "Upload file type is not supported.", HttpStatus.BAD_REQUEST),
    MESSAGE_QUEUE_UNAVAILABLE("4001", "Message queue is unavailable.", HttpStatus.SERVICE_UNAVAILABLE),
    NOTIFICATION_NOT_FOUND("5001", "Notification not found.", HttpStatus.NOT_FOUND),
    CHAT_CONVERSATION_NOT_FOUND("6001", "Chat conversation not found.", HttpStatus.NOT_FOUND),
    CHAT_MESSAGE_INVALID("6002", "Chat message is invalid.", HttpStatus.BAD_REQUEST),
    FRIEND_REQUEST_NOT_FOUND("7001", "Friend request not found.", HttpStatus.NOT_FOUND),
    FRIEND_REQUEST_INVALID("7002", "Friend request is invalid.", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatusCode statusCode;

    ErrorCode(String code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public HttpStatusCode getStatusCode() {
        return statusCode;
    }
}
