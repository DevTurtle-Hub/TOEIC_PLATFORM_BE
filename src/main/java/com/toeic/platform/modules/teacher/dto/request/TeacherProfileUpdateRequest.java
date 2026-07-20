package com.toeic.platform.modules.teacher.dto.request;

import com.toeic.platform.common.enumeration.Gender;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherProfileUpdateRequest {

    @Size(max = 100, message = "Họ tên không được vượt quá 100 ký tự")
    private String fullName;

    @Email(message = "Email không đúng định dạng")
    @Size(max = 255, message = "Email không được vượt quá 255 ký tự")
    private String email;

    @Size(max = 20, message = "Số điện thoại không được vượt quá 20 ký tự")
    private String phoneNumber;

    @Size(max = 500, message = "URL avatar không được vượt quá 500 ký tự")
    private String avatar;

    @Size(max = 500, message = "URL ảnh bìa không được vượt quá 500 ký tự")
    private String coverUrl;

    private Gender gender;

    @Size(max = 255, message = "Địa chỉ không được vượt quá 255 ký tự")
    private String address;

    @Size(max = 255, message = "Bằng cấp không được vượt quá 255 ký tự")
    private String degree;

    @Size(max = 255, message = "Chuyên ngành không được vượt quá 255 ký tự")
    private String major;

    @Size(max = 255, message = "Tên trường không được vượt quá 255 ký tự")
    private String university;

    @Min(value = 0, message = "Số năm kinh nghiệm không hợp lệ")
    @Max(value = 80, message = "Số năm kinh nghiệm không hợp lệ")
    private Integer experienceYears;

    @Size(max = 255, message = "Thông tin kinh nghiệm không được vượt quá 255 ký tự")
    private String experience;

    private List<@Size(max = 255, message = "Tên chứng chỉ không được vượt quá 255 ký tự") String> certifications;

    private String bio;

    @DecimalMin(value = "0.0", message = "Rating không hợp lệ")
    @DecimalMax(value = "5.0", message = "Rating không được vượt quá 5.0")
    private BigDecimal rating;

    @Min(value = 0, message = "Tổng số học viên không hợp lệ")
    private Integer totalStudents;

    @Size(max = 500, message = "Đường dẫn chứng chỉ không được vượt quá 500 ký tự")
    private String certificateUrl;
}
