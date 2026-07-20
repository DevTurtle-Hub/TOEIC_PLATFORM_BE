package com.toeic.platform.modules.friendship.mapper;

import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.friendship.dto.response.FriendRequestResponse;
import com.toeic.platform.modules.friendship.dto.response.FriendResponse;
import com.toeic.platform.modules.friendship.dto.response.FriendshipStatusResponse;
import com.toeic.platform.modules.friendship.entity.Friendship;
import com.toeic.platform.modules.friendship.enumeration.FriendshipStatus;
import org.springframework.stereotype.Component;

@Component
public class FriendshipMapper {

    public FriendResponse toFriendResponse(Friendship friendship, Integer currentUserId) {
        User friend = resolveOtherUser(friendship, currentUserId);
        return FriendResponse.builder()
                .friendshipId(friendship.getFriendshipId())
                .userId(friend.getUserId())
                .fullName(friend.getFullName())
                .email(friend.getEmail())
                .phoneNumber(friend.getPhoneNumber())
                .role(friend.getRole())
                .friendsSince(friendship.getRespondedAt())
                .build();
    }

    public FriendRequestResponse toRequestResponse(Friendship friendship, Integer currentUserId) {
        User requester = friendship.getRequester();
        User addressee = friendship.getAddressee();
        User friend = resolveOtherUser(friendship, currentUserId);
        return FriendRequestResponse.builder()
                .friendshipId(friendship.getFriendshipId())
                .status(friendship.getStatus())
                .requesterUserId(requester.getUserId())
                .requesterName(requester.getFullName())
                .requesterEmail(requester.getEmail())
                .requesterRole(requester.getRole())
                .addresseeUserId(addressee.getUserId())
                .addresseeName(addressee.getFullName())
                .addresseeEmail(addressee.getEmail())
                .addresseeRole(addressee.getRole())
                .friendUserId(friend.getUserId())
                .friendName(friend.getFullName())
                .friendEmail(friend.getEmail())
                .friendRole(friend.getRole())
                .incoming(addressee.getUserId().equals(currentUserId))
                .outgoing(requester.getUserId().equals(currentUserId))
                .requestedAt(friendship.getCreatedAt())
                .respondedAt(friendship.getRespondedAt())
                .build();
    }

    public FriendshipStatusResponse toStatusResponse(Integer targetUserId, Friendship friendship, Integer currentUserId) {
        if (friendship == null) {
            return FriendshipStatusResponse.builder()
                    .targetUserId(targetUserId)
                    .friends(false)
                    .pending(false)
                    .incoming(false)
                    .outgoing(false)
                    .build();
        }
        boolean accepted = friendship.getStatus() == FriendshipStatus.ACCEPTED;
        boolean pending = friendship.getStatus() == FriendshipStatus.PENDING;
        return FriendshipStatusResponse.builder()
                .targetUserId(targetUserId)
                .friendshipId(friendship.getFriendshipId())
                .status(friendship.getStatus())
                .friends(accepted)
                .pending(pending)
                .incoming(pending && friendship.getAddressee().getUserId().equals(currentUserId))
                .outgoing(pending && friendship.getRequester().getUserId().equals(currentUserId))
                .build();
    }

    private User resolveOtherUser(Friendship friendship, Integer currentUserId) {
        User requester = friendship.getRequester();
        User addressee = friendship.getAddressee();
        return requester.getUserId().equals(currentUserId) ? addressee : requester;
    }
}
