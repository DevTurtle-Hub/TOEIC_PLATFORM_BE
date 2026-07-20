package com.toeic.platform.modules.notification.mapper;

import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.notification.dto.response.NotificationResponse;
import com.toeic.platform.modules.notification.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification notification) {
        User recipient = notification.getRecipient();
        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .recipientUserId(recipient == null ? null : recipient.getUserId())
                .recipientRole(notification.getRecipientRole())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .linkUrl(notification.getLinkUrl())
                .courseId(notification.getCourseId())
                .actorUserId(notification.getActorUserId())
                .actorName(notification.getActorName())
                .metadata(notification.getMetadata())
                .read(notification.isReadStatus())
                .readAt(notification.getReadAt())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
