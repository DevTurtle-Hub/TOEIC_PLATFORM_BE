package com.toeic.platform.modules.notification.dto.response;

import com.toeic.platform.modules.auth.enumeration.UserRole;
import com.toeic.platform.modules.notification.enumeration.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {
    private Long notificationId;
    private Integer recipientUserId;
    private UserRole recipientRole;
    private NotificationType type;
    private String title;
    private String message;
    private String linkUrl;
    private Integer courseId;
    private Integer actorUserId;
    private String actorName;
    private String metadata;
    private boolean read;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;
}
