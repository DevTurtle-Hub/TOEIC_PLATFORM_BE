package com.toeic.platform.modules.teacher.dto.response;

import com.toeic.platform.modules.teacher.enumeration.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherResponse {
    // 1. Thông tin lấy từ bảng users
    private Integer userId;
    private String email;
    private String fullName;
    private String phoneNumber;

    // 2. Thông tin lấy từ bảng teachers
    private Integer teacherId;
    private String bio;
    private String experience;
    private String degree;
    private String certificateUrl;
    private VerificationStatus verificationStatus;
    private String verificationNote;
    private LocalDateTime verifiedAt;
}
