package com.toeic.platform.modules.friendship.dto.response;

import com.toeic.platform.modules.auth.enumeration.UserRole;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class FriendResponse {
    private Long friendshipId;
    private Integer userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private UserRole role;
    private LocalDateTime friendsSince;
}
