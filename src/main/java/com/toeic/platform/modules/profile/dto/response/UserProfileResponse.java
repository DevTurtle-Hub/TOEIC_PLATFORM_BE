package com.toeic.platform.modules.profile.dto.response;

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
public class UserProfileResponse {
    private Integer userId;
    private String fullName;
    private String email;
    private String phone;
    private String hobbies;
    private String bio;
    private String address;
    private String school;
    private String avatarUrl;
    private String coverUrl;
    private String socialLink;
    private Integer targetScore;
    private String baseLevel;
    private LocalDate examDate;
    private boolean priorityListening;
    private boolean priorityReading;
    private boolean priorityGrammar;
    private boolean notifyStudyDaily;
    private boolean notifyNewCourses;
    private String settings;
}
