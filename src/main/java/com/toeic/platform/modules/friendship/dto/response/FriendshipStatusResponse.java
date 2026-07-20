package com.toeic.platform.modules.friendship.dto.response;

import com.toeic.platform.modules.friendship.enumeration.FriendshipStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FriendshipStatusResponse {
    private Integer targetUserId;
    private boolean friends;
    private boolean pending;
    private boolean incoming;
    private boolean outgoing;
    private Long friendshipId;
    private FriendshipStatus status;
}
