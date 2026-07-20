package com.toeic.platform.modules.profile.repository;

import com.toeic.platform.modules.profile.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Integer> {

    List<UserProfile> findByNotifyNewCoursesTrue();
}
