package com.toeic.platform.common.exception;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.common.enumeration.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Bộ hứng và xử lý ngoại lệ tập trung toàn cục (Global Exception Handler).
 * <p>
 * Lớp này đóng vai trò như một Interceptor ở tầng Controller, tự động bắt tất cả các ngoại lệ (Exceptions)
 * xảy ra trong quá trình hệ thống vận hành và chuyển đổi chúng thành định dạng JSON chuẩn qua {@link ApiResponse}.
 * </p>
 *
 * @author VanQuy
 * @version 2.0
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Hứng và xử lý toàn bộ các ngoại lệ Runtime chưa được định nghĩa trước (Hệ thống sập ngầm, lỗi kết nối DB bất ngờ,...).
     * Trả về mã lỗi mặc định ẩn danh 9999 (Internal Server Error) để bảo mật thông tin log của Server.
     *
     * @param exception Đối tượng ngoại lệ hệ thống bắt được.
     * @return {@link ResponseEntity} bọc {@link ApiResponse} chứa thông tin lỗi hệ thống.
     */
    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<ApiResponse<Object>> handlingRuntimeException(Exception exception) {
        exception.printStackTrace();
        return ResponseEntity
                .status(ErrorCode.UNCATEGORIZED_EXCEPTION.getStatusCode())
                .body(ApiResponse.error(ErrorCode.UNCATEGORIZED_EXCEPTION));
    }

    /**
     * Hứng toàn bộ các ngoại lệ do logic nghiệp vụ (Business Logic) chủ động ném ra từ tầng Service.
     * (Ví dụ: Sai mật khẩu, trùng email, không tìm thấy khóa học TOEIC...).
     *
     * @param exception Đối tượng Custom Exception của hệ thống {@link AppException}.
     * @return {@link ResponseEntity} bọc {@link ApiResponse} chứa mã lỗi nghiệp vụ tương ứng.
     */
    @ExceptionHandler(value = AppException.class)
    public ResponseEntity<ApiResponse<Object>> handlingAppException(AppException exception) {
        ErrorCode errorCode = exception.getErrorCode();

        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(ApiResponse.<Object>builder()
                        .code(errorCode.getCode())
                        .message(exception.getMessage())
                        .build());
    }

    /**
     * Hứng và xử lý ngoại lệ khi dữ liệu đầu vào không vượt qua bộ lọc Validation (@Valid, @NotBlank, @Size,...).
     * Hệ thống sẽ tự động bóc tách 'defaultMessage' của lỗi Validation để ánh xạ thành một {@link ErrorCode} tương ứng.
     *
     * @param exception Ngoại lệ xảy ra khi kiểm tra tính hợp lệ của tham số request đầu vào.
     * @return {@link ResponseEntity} bọc {@link ApiResponse} mô tả chi tiết lỗi validation.
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handlingValidation(MethodArgumentNotValidException exception) {

        String enumKey = exception.getFieldError().getDefaultMessage();
        ErrorCode errorCode = null;

        try {
            // Cố gắng ánh xạ chuỗi String sang hằng số Enum ErrorCode
            errorCode = ErrorCode.valueOf(enumKey);
        } catch (IllegalArgumentException e) {
            // Không map được → trả về message thân thiện gốc từ annotation validation
        }

        if (errorCode != null) {
            return ResponseEntity
                    .status(errorCode.getStatusCode())
                    .body(ApiResponse.error(errorCode));
        }

        // Trả về message gốc từ annotation validation (@NotBlank, @Size,...)
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Object>builder()
                        .code("1001")
                        .message(enumKey)
                        .build());
    }
}
