package com.toeic.platform.modules.teacher.mapper;

import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.teacher.dto.request.TeacherRegisterRequest;
import com.toeic.platform.modules.teacher.dto.response.TeacherResponse;
import com.toeic.platform.modules.teacher.entity.Teacher;
import org.springframework.stereotype.Component;

@Component
public class TeacherMapper {

    public Teacher toEntity(TeacherRegisterRequest request) {
        Teacher teacher = new Teacher();
        teacher.setBio(request.getBio());
        teacher.setExperience(request.getExperience());
        teacher.setCertificateUrl(request.getCertificateUrl());
        return teacher;
    }

    public TeacherResponse toResponse(Teacher teacher) {
        User user = teacher.getUser();
        return TeacherResponse.builder()
                .userId(user == null ? null : user.getUserId())
                .email(user == null ? null : user.getEmail())
                .fullName(user == null ? null : user.getFullName())
                .phoneNumber(user == null ? null : user.getPhoneNumber())
                .teacherId(teacher.getTeacherId())
                .bio(teacher.getBio())
                .experience(teacher.getExperience())
                .degree(null)
                .certificateUrl(teacher.getCertificateUrl())
                .verificationStatus(teacher.getVerificationStatus())
                .verificationNote(teacher.getVerificationNote())
                .verifiedAt(teacher.getVerifiedAt())
                .build();
    }
}
