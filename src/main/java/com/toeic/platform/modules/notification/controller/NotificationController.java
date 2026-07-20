package com.toeic.platform.modules.notification.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.modules.notification.dto.response.NotificationResponse;
import com.toeic.platform.modules.notification.dto.response.UnreadCountResponse;
import com.toeic.platform.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> getMyNotifications(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationService.getMyNotifications(unreadOnly, page, size)
        ));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<UnreadCountResponse>> getMyUnreadCount() {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getMyUnreadCount()));
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(@PathVariable Long notificationId) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.markAsRead(notificationId)));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<UnreadCountResponse>> markAllAsRead() {
        return ResponseEntity.ok(ApiResponse.success(notificationService.markAllAsRead()));
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Void>> deleteMyNotification(@PathVariable Long notificationId) {
        notificationService.deleteMyNotification(notificationId);
        return ResponseEntity.ok(ApiResponse.successMessage("Xóa thông báo thành công!"));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Integer>> deleteAllMyNotifications() {
        int deletedCount = notificationService.deleteAllMyNotifications();
        return ResponseEntity.ok(ApiResponse.success("Xóa toàn bộ lịch sử thông báo thành công!", deletedCount));
    }
}
