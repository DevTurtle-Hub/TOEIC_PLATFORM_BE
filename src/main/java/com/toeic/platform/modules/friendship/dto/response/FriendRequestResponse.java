package com.toeic.platform.modules.friendship.dto.response;

import com.toeic.platform.modules.auth.enumeration.UserRole;
import com.toeic.platform.modules.friendship.enumeration.FriendshipStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class FriendRequestResponse {
    private Long friendshipId;
    private FriendshipStatus status;
    private Integer requesterUserId;
    private String requesterName;
    private String requesterEmail;
    private UserRole requesterRole;
    private Integer addresseeUserId;
    private String addresseeName;
    private String addresseeEmail;
    private UserRole addresseeRole;
    private Integer friendUserId;
    private String friendName;
    private String friendEmail;
    private UserRole friendRole;
    private boolean incoming;
    private boolean outgoing;
    private LocalDateTime requestedAt;
    private LocalDateTime respondedAt;
}
