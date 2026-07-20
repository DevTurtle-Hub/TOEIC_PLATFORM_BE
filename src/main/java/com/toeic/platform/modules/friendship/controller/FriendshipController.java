package com.toeic.platform.modules.friendship.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.modules.friendship.dto.request.FriendRequestCreateRequest;
import com.toeic.platform.modules.friendship.dto.response.FriendRequestResponse;
import com.toeic.platform.modules.friendship.dto.response.FriendResponse;
import com.toeic.platform.modules.friendship.dto.response.FriendshipStatusResponse;
import com.toeic.platform.modules.friendship.service.FriendshipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendshipController {

    private final FriendshipService friendshipService;

    @PostMapping("/requests")
    public ResponseEntity<ApiResponse<FriendRequestResponse>> sendFriendRequest(
            @Valid @RequestBody FriendRequestCreateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(friendshipService.sendFriendRequest(request)));
    }

    @PatchMapping("/requests/{friendshipId}/accept")
    public ResponseEntity<ApiResponse<FriendRequestResponse>> acceptFriendRequest(@PathVariable Long friendshipId) {
        return ResponseEntity.ok(ApiResponse.success(friendshipService.acceptFriendRequest(friendshipId)));
    }

    @PatchMapping("/requests/{friendshipId}/reject")
    public ResponseEntity<ApiResponse<FriendRequestResponse>> rejectFriendRequest(@PathVariable Long friendshipId) {
        return ResponseEntity.ok(ApiResponse.success(friendshipService.rejectFriendRequest(friendshipId)));
    }

    @DeleteMapping("/requests/{friendshipId}")
    public ResponseEntity<ApiResponse<Void>> cancelFriendRequest(@PathVariable Long friendshipId) {
        friendshipService.cancelFriendRequest(friendshipId);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @DeleteMapping("/{friendUserId}")
    public ResponseEntity<ApiResponse<Void>> removeFriend(@PathVariable Integer friendUserId) {
        friendshipService.removeFriend(friendUserId);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<FriendResponse>>> getMyFriends(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(friendshipService.getMyFriends(page, size)));
    }

    @GetMapping("/requests/incoming")
    public ResponseEntity<ApiResponse<PageResponse<FriendRequestResponse>>> getIncomingRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(friendshipService.getIncomingRequests(page, size)));
    }

    @GetMapping("/requests/outgoing")
    public ResponseEntity<ApiResponse<PageResponse<FriendRequestResponse>>> getOutgoingRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(friendshipService.getOutgoingRequests(page, size)));
    }

    @GetMapping("/status/{targetUserId}")
    public ResponseEntity<ApiResponse<FriendshipStatusResponse>> getFriendshipStatus(@PathVariable Integer targetUserId) {
        return ResponseEntity.ok(ApiResponse.success(friendshipService.getFriendshipStatus(targetUserId)));
    }
}
