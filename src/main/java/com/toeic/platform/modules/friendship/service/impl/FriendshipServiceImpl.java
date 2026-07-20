package com.toeic.platform.modules.friendship.service.impl;

import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.utils.SecurityUtil;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.repository.UserRepository;
import com.toeic.platform.modules.friendship.dto.request.FriendRequestCreateRequest;
import com.toeic.platform.modules.friendship.dto.response.FriendRequestResponse;
import com.toeic.platform.modules.friendship.dto.response.FriendResponse;
import com.toeic.platform.modules.friendship.dto.response.FriendshipStatusResponse;
import com.toeic.platform.modules.friendship.entity.Friendship;
import com.toeic.platform.modules.friendship.enumeration.FriendshipStatus;
import com.toeic.platform.modules.friendship.mapper.FriendshipMapper;
import com.toeic.platform.modules.friendship.repository.FriendshipRepository;
import com.toeic.platform.modules.friendship.service.FriendshipService;
import com.toeic.platform.modules.notification.dto.request.NotificationCreateRequest;
import com.toeic.platform.modules.notification.enumeration.NotificationType;
import com.toeic.platform.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FriendshipServiceImpl implements FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    private final FriendshipMapper friendshipMapper;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public FriendRequestResponse sendFriendRequest(FriendRequestCreateRequest request) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Integer recipientUserId = request.getRecipientUserId();
        validateTargetUser(currentUserId, recipientUserId);

        User requester = getUser(currentUserId);
        User addressee = getUser(recipientUserId);
        Optional<Friendship> existingRelation = findRelation(currentUserId, recipientUserId);
        if (existingRelation.isPresent()) {
            Friendship existing = existingRelation.get();
            if (existing.getStatus() == FriendshipStatus.ACCEPTED) {
                throw new AppException(ErrorCode.FRIEND_REQUEST_INVALID, "Users are already friends.");
            }
            if (existing.getStatus() == FriendshipStatus.PENDING) {
                return friendshipMapper.toRequestResponse(existing, currentUserId);
            }
        }

        Friendship friendship = existingRelation
                .map(existing -> refreshRequest(existing, requester, addressee))
                .orElseGet(() -> createRequest(requester, addressee, currentUserId, recipientUserId));
        notifyFriendship(addressee, NotificationType.FRIEND_REQUEST_RECEIVED,
                "Bạn có lời mời kết bạn mới",
                requester.getFullName() + " đã gửi lời mời kết bạn.",
                requester,
                friendship,
                "/friends/requests/incoming");
        return friendshipMapper.toRequestResponse(friendship, currentUserId);
    }

    private Friendship createRequest(User requester, User addressee, Integer currentUserId, Integer recipientUserId) {
        return friendshipRepository.save(Friendship.builder()
                .requester(requester)
                .addressee(addressee)
                .userOneId(Math.min(currentUserId, recipientUserId))
                .userTwoId(Math.max(currentUserId, recipientUserId))
                .status(FriendshipStatus.PENDING)
                .build());
    }

    @Override
    @Transactional
    public FriendRequestResponse acceptFriendRequest(Long friendshipId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Friendship friendship = getFriendship(friendshipId);
        validateAddressee(friendship, currentUserId);
        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new AppException(ErrorCode.FRIEND_REQUEST_INVALID, "Friend request is not pending.");
        }

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        friendship.setRespondedAt(LocalDateTime.now());
        Friendship saved = friendshipRepository.save(friendship);

        notifyFriendship(friendship.getRequester(), NotificationType.FRIEND_REQUEST_ACCEPTED,
                "Lời mời kết bạn đã được chấp nhận",
                friendship.getAddressee().getFullName() + " đã chấp nhận lời mời kết bạn.",
                friendship.getAddressee(),
                saved,
                "/friends");
        return friendshipMapper.toRequestResponse(saved, currentUserId);
    }

    @Override
    @Transactional
    public FriendRequestResponse rejectFriendRequest(Long friendshipId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Friendship friendship = getFriendship(friendshipId);
        validateAddressee(friendship, currentUserId);
        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new AppException(ErrorCode.FRIEND_REQUEST_INVALID, "Friend request is not pending.");
        }

        friendship.setStatus(FriendshipStatus.DECLINED);
        friendship.setRespondedAt(LocalDateTime.now());
        Friendship saved = friendshipRepository.save(friendship);

        notifyFriendship(friendship.getRequester(), NotificationType.FRIEND_REQUEST_REJECTED,
                "Lời mời kết bạn đã bị từ chối",
                friendship.getAddressee().getFullName() + " đã từ chối lời mời kết bạn.",
                friendship.getAddressee(),
                saved,
                "/friends/requests/outgoing");
        return friendshipMapper.toRequestResponse(saved, currentUserId);
    }

    @Override
    @Transactional
    public void cancelFriendRequest(Long friendshipId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Friendship friendship = getFriendship(friendshipId);
        if (!friendship.getRequester().getUserId().equals(currentUserId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Only requester can cancel this friend request.");
        }
        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new AppException(ErrorCode.FRIEND_REQUEST_INVALID, "Only pending request can be canceled.");
        }
        friendshipRepository.delete(friendship);
    }

    @Override
    @Transactional
    public void removeFriend(Integer friendUserId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Friendship friendship = findRelation(currentUserId, friendUserId)
                .orElseThrow(() -> new AppException(ErrorCode.FRIEND_REQUEST_NOT_FOUND));
        if (friendship.getStatus() != FriendshipStatus.ACCEPTED) {
            throw new AppException(ErrorCode.FRIEND_REQUEST_INVALID, "Users are not friends.");
        }
        friendshipRepository.delete(friendship);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FriendResponse> getMyFriends(int page, int size) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Page<Friendship> friendships = friendshipRepository.findFriends(currentUserId, createPageable(page, size));
        return PageResponse.<FriendResponse>builder()
                .currentPage(friendships.getNumber())
                .pageSize(friendships.getSize())
                .totalElements(friendships.getTotalElements())
                .totalPages(friendships.getTotalPages())
                .data(friendships.map(friendship -> friendshipMapper.toFriendResponse(friendship, currentUserId)).getContent())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FriendRequestResponse> getIncomingRequests(int page, int size) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Page<Friendship> requests = friendshipRepository.findByAddresseeUserIdAndStatusOrderByCreatedAtDesc(
                currentUserId,
                FriendshipStatus.PENDING,
                createPageable(page, size)
        );
        return toRequestPage(requests, currentUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FriendRequestResponse> getOutgoingRequests(int page, int size) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Page<Friendship> requests = friendshipRepository.findByRequesterUserIdAndStatusOrderByCreatedAtDesc(
                currentUserId,
                FriendshipStatus.PENDING,
                createPageable(page, size)
        );
        return toRequestPage(requests, currentUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public FriendshipStatusResponse getFriendshipStatus(Integer targetUserId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        validateTargetUser(currentUserId, targetUserId);
        return friendshipMapper.toStatusResponse(
                targetUserId,
                findRelation(currentUserId, targetUserId).orElse(null),
                currentUserId
        );
    }

    private Friendship refreshRequest(Friendship friendship, User requester, User addressee) {
        if (friendship.getStatus() == FriendshipStatus.ACCEPTED) {
            throw new AppException(ErrorCode.FRIEND_REQUEST_INVALID, "Users are already friends.");
        }
        if (friendship.getStatus() == FriendshipStatus.PENDING) {
            return friendship;
        }
        friendship.setRequester(requester);
        friendship.setAddressee(addressee);
        friendship.setStatus(FriendshipStatus.PENDING);
        friendship.setRespondedAt(null);
        return friendshipRepository.save(friendship);
    }

    private PageResponse<FriendRequestResponse> toRequestPage(Page<Friendship> page, Integer currentUserId) {
        return PageResponse.<FriendRequestResponse>builder()
                .currentPage(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .data(page.map(friendship -> friendshipMapper.toRequestResponse(friendship, currentUserId)).getContent())
                .build();
    }

    private Friendship getFriendship(Long friendshipId) {
        return friendshipRepository.findByFriendshipId(friendshipId)
                .orElseThrow(() -> new AppException(ErrorCode.FRIEND_REQUEST_NOT_FOUND));
    }

    private User getUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    private Optional<Friendship> findRelation(Integer currentUserId, Integer targetUserId) {
        return friendshipRepository.findByUserOneIdAndUserTwoId(
                Math.min(currentUserId, targetUserId),
                Math.max(currentUserId, targetUserId)
        );
    }

    private void validateAddressee(Friendship friendship, Integer currentUserId) {
        if (!friendship.getAddressee().getUserId().equals(currentUserId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Only request recipient can respond.");
        }
    }

    private void validateTargetUser(Integer currentUserId, Integer targetUserId) {
        if (targetUserId == null || currentUserId.equals(targetUserId)) {
            throw new AppException(ErrorCode.FRIEND_REQUEST_INVALID, "Invalid friend target.");
        }
    }

    private void notifyFriendship(
            User recipient,
            NotificationType type,
            String title,
            String message,
            User actor,
            Friendship friendship,
            String linkUrl
    ) {
        notificationService.notifyUser(recipient.getUserId(), NotificationCreateRequest.builder()
                .type(type)
                .title(title)
                .message(message)
                .linkUrl(linkUrl)
                .actorUserId(actor.getUserId())
                .actorName(actor.getFullName())
                .metadata(buildFriendshipMetadata(type, actor, friendship))
                .build());
    }

    private String buildFriendshipMetadata(NotificationType type, User actor, Friendship friendship) {
        return String.format(
                "{\"action\":\"%s\",\"friendshipId\":%d,\"friendUserId\":%d,\"status\":\"%s\"}",
                type.name(),
                friendship.getFriendshipId(),
                actor.getUserId(),
                friendship.getStatus().name()
        );
    }

    private Pageable createPageable(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }
}
