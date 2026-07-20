package com.toeic.platform.modules.teacher.dto.response;

import com.toeic.platform.common.enumeration.Gender;
import com.toeic.platform.modules.teacher.enumeration.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
    private String name;
    private String phoneNumber;

    // 2. Thông tin lấy từ bảng teachers
    private Integer teacherId;
    private String bio;
    private String avatar;
    private String coverUrl;
    private Gender gender;
    private String address;
    private String experience;
    private String degree;
    private String major;
    private String university;
    private Integer experienceYears;
    private List<String> certifications;
    private BigDecimal rating;
    private Integer totalStudents;
    private String certificateUrl;
    private VerificationStatus verificationStatus;
    private String verificationNote;
    private LocalDateTime verifiedAt;
}
