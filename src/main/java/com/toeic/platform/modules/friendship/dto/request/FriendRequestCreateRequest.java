package com.toeic.platform.modules.friendship.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FriendRequestCreateRequest {

    @NotNull(message = "recipientUserId is required")
    private Integer recipientUserId;
}
