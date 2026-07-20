package com.toeic.platform.modules.profile.entity;

import com.toeic.platform.common.entity.BaseEntity;
import com.toeic.platform.modules.auth.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile extends BaseEntity {

    @Id
    @Column(name = "user_id")
    private Integer userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "hobbies", length = 255)
    private String hobbies;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "school", length = 255)
    private String school;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    @Column(name = "social_link", length = 500)
    private String socialLink;

    @Column(name = "target_score")
    private Integer targetScore;

    @Column(name = "base_level", length = 100)
    private String baseLevel;

    @Column(name = "exam_date")
    private LocalDate examDate;

    @Column(name = "priority_listening", nullable = false)
    @Builder.Default
    private boolean priorityListening = false;

    @Column(name = "priority_reading", nullable = false)
    @Builder.Default
    private boolean priorityReading = false;

    @Column(name = "priority_grammar", nullable = false)
    @Builder.Default
    private boolean priorityGrammar = false;

    @Column(name = "notify_study_daily", nullable = false)
    @Builder.Default
    private boolean notifyStudyDaily = false;

    @Column(name = "notify_new_courses", nullable = false)
    @Builder.Default
    private boolean notifyNewCourses = false;

    @Column(name = "settings", columnDefinition = "TEXT")
    @Builder.Default
    private String settings = "{}";
}
