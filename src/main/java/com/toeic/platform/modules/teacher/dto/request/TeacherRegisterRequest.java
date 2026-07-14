package com.toeic.platform.modules.teacher.dto.request;

import com.toeic.platform.common.annotation.UniqueEmail;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Gói tin yêu cầu đăng ký tài khoản dành riêng cho đối tượng Giáo viên (Teacher Registration Request DTO).
 * Chứa toàn bộ thông tin tài khoản cơ bản và hồ sơ năng lực chuyên môn để gửi lên Server.
 *
 * @author YourName
 * @version 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherRegisterRequest {

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 255, message = "Email không được vượt quá 255 ký tự")
    @UniqueEmail
    private String email;

    @NotBlank(message = "Mật khẩu không được để trống")
    @Size(min = 6, message = "Mật khẩu phải từ 6 ký tự trở lên")
    @Size(max = 255, message = "Mật khẩu không được vượt quá 255 ký tự")
    private String password;

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(max = 100, message = "Họ tên không được vượt quá 100 ký tự")
    private String fullName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(
            regexp = "^(0[3|5|7|8|9])+([0-9]{8})$",
            message = "Số điện thoại không đúng định dạng (phải bao gồm 10 chữ số và bắt đầu bằng đầu số VN như 03, 05, 07, 08, 09)"
    )
    private String phoneNumber;


    // =========================================================================
    // 2. THÔNG TIN HỒ SƠ CHUYÊN MÔN (Lưu vào bảng teachers)
    // =========================================================================

    /**
     * Tiểu sử hoặc đoạn giới thiệu bản thân ngắn gọn của giáo viên.
     */
    private String bio;

    /**
     * Kinh nghiệm làm việc hoặc giảng dạy (Ví dụ: "5 năm luyện thi tại trung tâm X").
     */
    @Size(max = 255, message = "Thông tin kinh nghiệm không được vượt quá 255 ký tự")
    private String experience;

    /**
     * Đường dẫn (URL) ảnh hoặc file chứng chỉ chuyên môn của giáo viên.
     */
    @NotBlank(message = "Đường dẫn minh chứng chứng chỉ không được để trống")
    @Size(max = 500, message = "Đường dẫn chứng chỉ không được vượt quá 500 ký tự")
    private String certificateUrl;
}
