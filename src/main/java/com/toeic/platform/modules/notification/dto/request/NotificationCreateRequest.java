package com.toeic.platform.modules.notification.dto.request;

import com.toeic.platform.modules.notification.enumeration.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationCreateRequest {
    private NotificationType type;
    private String title;
    private String message;
    private String linkUrl;
    private Integer courseId;
    private Integer actorUserId;
    private String actorName;
    private String metadata;
}
