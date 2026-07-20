package com.toeic.platform.modules.profile.service;

import com.toeic.platform.modules.profile.dto.request.UserProfileUpdateRequest;
import com.toeic.platform.modules.profile.dto.response.UserProfileResponse;

public interface UserProfileService {

    UserProfileResponse getProfile(Integer userId);

    UserProfileResponse updateProfile(Integer userId, UserProfileUpdateRequest request);
}
