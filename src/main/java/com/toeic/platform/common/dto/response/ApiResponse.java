package com.toeic.platform.common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.toeic.platform.common.enumeration.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cấu trúc vỏ bọc phản hồi API chuẩn toàn cục (Global API Response Envelope).
 * Tích hợp các Factory Methods tĩnh nhằm tối ưu hóa việc khởi tạo phản hồi nhanh tại Controller.
 *
 * @param <T> Kiểu dữ liệu của phần kết quả nghiệp vụ trả về (result body).
 * @author YourName
 * @version 3.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    @Builder.Default
    private String code = "1000";

    @Builder.Default
    private String message = "Success";

    private T result;

    // =========================================================================
    // FACTORY METHODS - ĐÂY LÀ PHẦN NÂNG CẤP CHUẨN SENIOR DEV
    // =========================================================================

    /**
     * Tạo phản hồi thành công cơ bản không kèm dữ liệu trả về (Dùng cho API DELETE hoặc hành động xử lý lệnh).
     * <p>JSON trả về: {@code { "code": "1000", "message": "Success" }}</p>
     *
     * @return {@link ApiResponse} mặc định thành công.
     */
    public static <T> ApiResponse<T> success() {
        return ApiResponse.<T>builder().build();
    }

    /**
     * Tạo phản hồi thành công kèm theo dữ liệu kết quả thực tế.
     * <p>JSON trả về: {@code { "code": "1000", "message": "Success", "result": {...} }}</p>
     *
     * @param result Dữ liệu nghiệp vụ cần trả về cho Client.
     * @return {@link ApiResponse} chứa dữ liệu.
     */
    public static <T> ApiResponse<T> success(T result) {
        return ApiResponse.<T>builder()
                .result(result)
                .build();
    }

    /**
     * Tạo phản hồi thành công kèm theo một thông điệp tùy biến cụ thể và dữ liệu kết quả.
     * <p>JSON trả về: {@code { "code": "1000", "message": "Login successfully.", "result": {...} }}</p>
     *
     * @param message Thông điệp thành công (Ví dụ: Lấy từ AuthConstant.Message).
     * @param result  Dữ liệu nghiệp vụ cần trả về.
     * @return {@link ApiResponse} cấu hình đầy đủ.
     */
    public static <T> ApiResponse<T> success(String message, T result) {
        return ApiResponse.<T>builder()
                .message(message)
                .result(result)
                .build();
    }

    /**
     * Tạo nhanh một phản hồi thành công chỉ chứa thông điệp tùy biến (Dùng cho API POST xử lý ngầm, Đăng ký thành công,...).
     * <p>JSON trả về: {@code { "code": "1000", "message": "Mô tả ở đây" }}</p>
     *
     * @param message Thông điệp thành công.
     * @return {@link ApiResponse} chỉ chứa message.
     */
    public static <T> ApiResponse<T> successMessage(String message) {
        return ApiResponse.<T>builder()
                .message(message)
                .build();
    }

    /**
     * Tạo phản hồi thất bại dựa trên cấu trúc tập trung định nghĩa sẵn của {@link ErrorCode}.
     * Hàm này cực kỳ hữu ích khi sử dụng trực tiếp trong bộ hứng lỗi tập trung {@code GlobalExceptionHandler}.
     *
     * @param errorCode Đối tượng Enum chứa thông tin mã lỗi và thông điệp lỗi hệ thống.
     * @return {@link ApiResponse} chứa thông tin lỗi tường minh.
     */
    public static <T> ApiResponse<T> error(ErrorCode errorCode) {
        return ApiResponse.<T>builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
    }
}