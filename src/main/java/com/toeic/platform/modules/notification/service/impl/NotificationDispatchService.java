package com.toeic.platform.modules.notification.service.impl;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.repository.UserRepository;
import com.toeic.platform.modules.notification.dto.request.NotificationCreateRequest;
import com.toeic.platform.modules.notification.dto.response.NotificationResponse;
import com.toeic.platform.modules.notification.entity.Notification;
import com.toeic.platform.modules.notification.mapper.NotificationMapper;
import com.toeic.platform.modules.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationDispatchService {

    private static final String USER_NOTIFICATION_DESTINATION = "/queue/notifications";

    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void persistAndPush(Integer recipientUserId, NotificationCreateRequest request) {
        User recipient = userRepository.findById(recipientUserId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND, "Notification recipient not found."));

        Notification notification = Notification.builder()
                .recipient(recipient)
                .recipientRole(recipient.getRole())
                .type(request.getType())
                .title(request.getTitle())
                .message(request.getMessage())
                .linkUrl(request.getLinkUrl())
                .courseId(request.getCourseId())
                .actorUserId(request.getActorUserId())
                .actorName(request.getActorName())
                .metadata(request.getMetadata())
                .build();

        NotificationResponse response = notificationMapper.toResponse(notificationRepository.saveAndFlush(notification));
        log.info("Persisted notification id={} recipientUserId={} type={}",
                response.getNotificationId(), recipientUserId, request.getType());

        messagingTemplate.convertAndSendToUser(
                String.valueOf(recipientUserId),
                USER_NOTIFICATION_DESTINATION,
                response
        );
        log.info("Pushed notification id={} recipientUserId={} destination={}",
                response.getNotificationId(), recipientUserId, USER_NOTIFICATION_DESTINATION);
    }
}
