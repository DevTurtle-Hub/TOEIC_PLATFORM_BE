package com.toeic.platform.modules.profile.service.impl;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.repository.UserRepository;
import com.toeic.platform.modules.profile.dto.request.UserProfileUpdateRequest;
import com.toeic.platform.modules.profile.dto.response.UserProfileResponse;
import com.toeic.platform.modules.profile.entity.UserProfile;
import com.toeic.platform.modules.profile.mapper.UserProfileMapper;
import com.toeic.platform.modules.profile.repository.UserProfileRepository;
import com.toeic.platform.modules.profile.service.UserProfileService;
import com.toeic.platform.modules.notification.dto.request.NotificationCreateRequest;
import com.toeic.platform.modules.notification.enumeration.NotificationType;
import com.toeic.platform.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserProfileMapper userProfileMapper;
    private final NotificationService notificationService;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Integer userId) {
        User user = getUser(userId);
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseGet(() -> buildDefaultProfile(user));
        return userProfileMapper.toResponse(user, profile);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(Integer userId, UserProfileUpdateRequest request) {
        User user = getUser(userId);
        updateUser(user, request);

        UserProfile profile = userProfileRepository.findById(userId)
                .orElseGet(() -> buildDefaultProfile(user));
        userProfileMapper.updateEntity(profile, request);

        User savedUser = userRepository.save(user);
        UserProfile savedProfile = userProfileRepository.save(profile);
        notificationService.notifyUser(savedUser.getUserId(), NotificationCreateRequest.builder()
                .type(NotificationType.PROFILE_UPDATED)
                .title("Đã cập nhật hồ sơ")
                .message("Thông tin hồ sơ của bạn đã được cập nhật.")
                .linkUrl("/profile")
                .actorUserId(savedUser.getUserId())
                .actorName(savedUser.getFullName())
                .build());
        return userProfileMapper.toResponse(savedUser, savedProfile);
    }

    private User getUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND, "User not found."));
    }

    private void updateUser(User user, UserProfileUpdateRequest request) {
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            ensureEmailAvailable(user.getUserId(), request.getEmail());
            user.setEmail(request.getEmail().trim());
        }
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            ensurePhoneAvailable(user.getUserId(), request.getPhone());
            user.setPhoneNumber(request.getPhone().trim());
        }
    }

    private void ensureEmailAvailable(Integer currentUserId, String email) {
        userRepository.findByEmail(email.trim())
                .filter(existingUser -> !existingUser.getUserId().equals(currentUserId))
                .ifPresent(existingUser -> {
                    throw new AppException(ErrorCode.USER_EXISTED, "Email already exists.");
                });
    }

    private void ensurePhoneAvailable(Integer currentUserId, String phoneNumber) {
        userRepository.findByPhoneNumber(phoneNumber.trim())
                .filter(existingUser -> !existingUser.getUserId().equals(currentUserId))
                .ifPresent(existingUser -> {
                    throw new AppException(ErrorCode.USER_EXISTED, "Phone number already exists.");
                });
    }

    private UserProfile buildDefaultProfile(User user) {
        return UserProfile.builder()
                .user(user)
                .settings("{}")
                .build();
    }
}
