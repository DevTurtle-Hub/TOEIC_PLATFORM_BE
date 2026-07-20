package com.toeic.platform.modules.notification.service;

import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.modules.notification.dto.request.NotificationCreateRequest;
import com.toeic.platform.modules.notification.dto.response.NotificationResponse;
import com.toeic.platform.modules.notification.dto.response.UnreadCountResponse;

public interface NotificationService {
    void notifyUser(Integer recipientUserId, NotificationCreateRequest request);

    PageResponse<NotificationResponse> getMyNotifications(boolean unreadOnly, int page, int size);

    UnreadCountResponse getMyUnreadCount();

    NotificationResponse markAsRead(Long notificationId);

    UnreadCountResponse markAllAsRead();

    void deleteMyNotification(Long notificationId);

    int deleteAllMyNotifications();
}
