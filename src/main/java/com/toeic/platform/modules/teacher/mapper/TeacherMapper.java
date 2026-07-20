package com.toeic.platform.modules.teacher.mapper;

import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.teacher.dto.request.TeacherProfileUpdateRequest;
import com.toeic.platform.modules.teacher.dto.request.TeacherRegisterRequest;
import com.toeic.platform.modules.teacher.dto.response.TeacherResponse;
import com.toeic.platform.modules.teacher.entity.Teacher;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TeacherMapper {

    public Teacher toEntity(TeacherRegisterRequest request) {
        Teacher teacher = new Teacher();
        teacher.setBio(request.getBio());
        teacher.setExperience(request.getExperience());
        teacher.setCertificateUrl(request.getCertificateUrl());
        return teacher;
    }

    public void updateEntity(Teacher teacher, TeacherProfileUpdateRequest request) {
        if (request.getAvatar() != null) {
            teacher.setAvatar(request.getAvatar());
        }
        if (request.getCoverUrl() != null) {
            teacher.setCoverUrl(request.getCoverUrl());
        }
        if (request.getGender() != null) {
            teacher.setGender(request.getGender());
        }
        if (request.getAddress() != null) {
            teacher.setAddress(request.getAddress());
        }
        if (request.getDegree() != null) {
            teacher.setDegree(request.getDegree());
        }
        if (request.getMajor() != null) {
            teacher.setMajor(request.getMajor());
        }
        if (request.getUniversity() != null) {
            teacher.setUniversity(request.getUniversity());
        }
        if (request.getExperienceYears() != null) {
            teacher.setExperienceYears(request.getExperienceYears());
        }
        if (request.getExperience() != null) {
            teacher.setExperience(request.getExperience());
        }
        if (request.getCertifications() != null) {
            teacher.setCertifications(normalizeCertifications(request.getCertifications()));
        }
        if (request.getBio() != null) {
            teacher.setBio(request.getBio());
        }
        if (request.getRating() != null) {
            teacher.setRating(request.getRating());
        }
        if (request.getTotalStudents() != null) {
            teacher.setTotalStudents(request.getTotalStudents());
        }
        if (request.getCertificateUrl() != null) {
            teacher.setCertificateUrl(request.getCertificateUrl());
        }
    }

    public TeacherResponse toResponse(Teacher teacher) {
        User user = teacher.getUser();
        String fullName = user == null ? null : user.getFullName();
        return TeacherResponse.builder()
                .userId(user == null ? null : user.getUserId())
                .email(user == null ? null : user.getEmail())
                .fullName(fullName)
                .name(fullName)
                .phoneNumber(user == null ? null : user.getPhoneNumber())
                .teacherId(teacher.getTeacherId())
                .bio(teacher.getBio())
                .avatar(teacher.getAvatar())
                .coverUrl(teacher.getCoverUrl())
                .gender(teacher.getGender())
                .address(teacher.getAddress())
                .experience(teacher.getExperience())
                .degree(teacher.getDegree())
                .major(teacher.getMajor())
                .university(teacher.getUniversity())
                .experienceYears(teacher.getExperienceYears())
                .certifications(normalizeCertifications(teacher.getCertifications()))
                .rating(teacher.getRating())
                .totalStudents(teacher.getTotalStudents())
                .certificateUrl(teacher.getCertificateUrl())
                .verificationStatus(teacher.getVerificationStatus())
                .verificationNote(teacher.getVerificationNote())
                .verifiedAt(teacher.getVerifiedAt())
                .build();
    }

    private List<String> normalizeCertifications(List<String> certifications) {
        if (certifications == null) {
            return new ArrayList<>();
        }
        return certifications.stream()
                .filter(certification -> certification != null && !certification.isBlank())
                .map(String::trim)
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }
}
