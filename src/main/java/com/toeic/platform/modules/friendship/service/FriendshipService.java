package com.toeic.platform.modules.friendship.service;

import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.modules.friendship.dto.request.FriendRequestCreateRequest;
import com.toeic.platform.modules.friendship.dto.response.FriendRequestResponse;
import com.toeic.platform.modules.friendship.dto.response.FriendResponse;
import com.toeic.platform.modules.friendship.dto.response.FriendshipStatusResponse;

public interface FriendshipService {
    FriendRequestResponse sendFriendRequest(FriendRequestCreateRequest request);

    FriendRequestResponse acceptFriendRequest(Long friendshipId);

    FriendRequestResponse rejectFriendRequest(Long friendshipId);

    void cancelFriendRequest(Long friendshipId);

    void removeFriend(Integer friendUserId);

    PageResponse<FriendResponse> getMyFriends(int page, int size);

    PageResponse<FriendRequestResponse> getIncomingRequests(int page, int size);

    PageResponse<FriendRequestResponse> getOutgoingRequests(int page, int size);

    FriendshipStatusResponse getFriendshipStatus(Integer targetUserId);
}
