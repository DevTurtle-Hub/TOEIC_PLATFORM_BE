package com.toeic.platform.modules.profile.mapper;

import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.profile.dto.request.UserProfileUpdateRequest;
import com.toeic.platform.modules.profile.dto.response.UserProfileResponse;
import com.toeic.platform.modules.profile.entity.UserProfile;
import org.springframework.stereotype.Component;

@Component
public class UserProfileMapper {

    public UserProfileResponse toResponse(User user, UserProfile profile) {
        return UserProfileResponse.builder()
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhoneNumber())
                .hobbies(profile.getHobbies())
                .bio(profile.getBio())
                .address(profile.getAddress())
                .school(profile.getSchool())
                .avatarUrl(profile.getAvatarUrl())
                .coverUrl(profile.getCoverUrl())
                .socialLink(profile.getSocialLink())
                .targetScore(profile.getTargetScore())
                .baseLevel(profile.getBaseLevel())
                .examDate(profile.getExamDate())
                .priorityListening(profile.isPriorityListening())
                .priorityReading(profile.isPriorityReading())
                .priorityGrammar(profile.isPriorityGrammar())
                .notifyStudyDaily(profile.isNotifyStudyDaily())
                .notifyNewCourses(profile.isNotifyNewCourses())
                .settings(profile.getSettings())
                .build();
    }

    public void updateEntity(UserProfile profile, UserProfileUpdateRequest request) {
        profile.setHobbies(request.getHobbies());
        profile.setBio(request.getBio());
        profile.setAddress(request.getAddress());
        profile.setSchool(request.getSchool());
        profile.setAvatarUrl(request.getAvatarUrl());
        profile.setCoverUrl(request.getCoverUrl());
        profile.setSocialLink(request.getSocialLink());
        profile.setTargetScore(request.getTargetScore());
        profile.setBaseLevel(request.getBaseLevel());
        profile.setExamDate(request.getExamDate());
        profile.setPriorityListening(Boolean.TRUE.equals(request.getPriorityListening()));
        profile.setPriorityReading(Boolean.TRUE.equals(request.getPriorityReading()));
        profile.setPriorityGrammar(Boolean.TRUE.equals(request.getPriorityGrammar()));
        profile.setNotifyStudyDaily(Boolean.TRUE.equals(request.getNotifyStudyDaily()));
        profile.setNotifyNewCourses(Boolean.TRUE.equals(request.getNotifyNewCourses()));
        profile.setSettings(request.getSettings() == null || request.getSettings().isBlank() ? "{}" : request.getSettings());
    }
}
