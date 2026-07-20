package com.toeic.platform.modules.profile.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.modules.profile.dto.request.UserProfileUpdateRequest;
import com.toeic.platform.modules.profile.dto.response.UserProfileResponse;
import com.toeic.platform.modules.profile.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user-profiles")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;

    @GetMapping("/{userId:[0-9]+}")
    @Operation(summary = "Lấy hồ sơ học viên theo userId")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(@PathVariable Integer userId) {
        return ResponseEntity.ok(ApiResponse.success(userProfileService.getProfile(userId)));
    }

    @PutMapping("/{userId:[0-9]+}")
    @Operation(summary = "Cập nhật hồ sơ học viên")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @PathVariable Integer userId,
            @Valid @RequestBody UserProfileUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(userProfileService.updateProfile(userId, request)));
    }
}
