package com.toeic.platform.modules.profile.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileUpdateRequest {

    @Size(max = 100, message = "Họ tên không được vượt quá 100 ký tự")
    private String fullName;

    @Email(message = "Email không đúng định dạng")
    @Size(max = 255, message = "Email không được vượt quá 255 ký tự")
    private String email;

    @Size(max = 20, message = "Số điện thoại không được vượt quá 20 ký tự")
    private String phone;

    @Size(max = 255, message = "Sở thích không được vượt quá 255 ký tự")
    private String hobbies;

    private String bio;

    @Size(max = 255, message = "Địa chỉ không được vượt quá 255 ký tự")
    private String address;

    @Size(max = 255, message = "Tên trường không được vượt quá 255 ký tự")
    private String school;

    @Size(max = 500, message = "URL avatar không được vượt quá 500 ký tự")
    private String avatarUrl;

    @Size(max = 500, message = "URL ảnh bìa không được vượt quá 500 ký tự")
    private String coverUrl;

    @Size(max = 500, message = "Liên kết mạng xã hội không được vượt quá 500 ký tự")
    private String socialLink;

    @Min(value = 0, message = "Mục tiêu điểm TOEIC không hợp lệ")
    @Max(value = 990, message = "Mục tiêu điểm TOEIC không được vượt quá 990")
    private Integer targetScore;

    @Size(max = 100, message = "Trình độ nền không được vượt quá 100 ký tự")
    private String baseLevel;

    private LocalDate examDate;

    private Boolean priorityListening;
    private Boolean priorityReading;
    private Boolean priorityGrammar;
    private Boolean notifyStudyDaily;
    private Boolean notifyNewCourses;
    private String settings;
}
