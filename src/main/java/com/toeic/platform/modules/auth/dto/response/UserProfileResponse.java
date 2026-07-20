package com.toeic.platform.modules.auth.dto.response;

import com.toeic.platform.modules.auth.enumeration.AccountStatus;
import com.toeic.platform.modules.auth.enumeration.AuthProvider;
import com.toeic.platform.modules.auth.enumeration.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Integer userId;
    private Integer teacherId;
    private String email;
    private String fullName;
    private String phoneNumber;
    private UserRole role;
    private AccountStatus status;
    private AuthProvider provider;
    private OffsetDateTime lastLoginAt;
}
