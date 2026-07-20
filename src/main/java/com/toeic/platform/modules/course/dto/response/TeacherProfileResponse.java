package com.toeic.platform.modules.course.dto.response;

import com.toeic.platform.common.enumeration.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherProfileResponse {
    private Integer teacherId;
    private Integer userId;
    private String name;
    private String email;
    private String phoneNumber;
    private String avatar;
    private String coverUrl;
    private Gender gender;
    private String address;
    private String degree;
    private String major;
    private String university;
    private Integer experienceYears;
    private List<String> certifications;
    private String bio;
    private Double rating;
    private Integer totalStudents;
}
