package com.toeic.platform.modules.notification.service.impl;

import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.utils.SecurityUtil;
import com.toeic.platform.modules.notification.dto.request.NotificationCreateRequest;
import com.toeic.platform.modules.notification.dto.response.NotificationResponse;
import com.toeic.platform.modules.notification.dto.response.UnreadCountResponse;
import com.toeic.platform.modules.notification.entity.Notification;
import com.toeic.platform.modules.notification.mapper.NotificationMapper;
import com.toeic.platform.modules.notification.repository.NotificationRepository;
import com.toeic.platform.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationDispatchService notificationDispatchService;

    @Override
    public void notifyUser(Integer recipientUserId, NotificationCreateRequest request) {
        if (recipientUserId == null || request == null || request.getType() == null) {
            return;
        }

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            dispatchSafely(recipientUserId, request);
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                dispatchSafely(recipientUserId, request);
            }
        });
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getMyNotifications(boolean unreadOnly, int page, int size) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Pageable pageable = createPageable(page, size);
        Page<Notification> notifications = unreadOnly
                ? notificationRepository.findByRecipientUserIdAndReadStatusFalse(currentUserId, pageable)
                : notificationRepository.findByRecipientUserId(currentUserId, pageable);

        return PageResponse.<NotificationResponse>builder()
                .currentPage(notifications.getNumber())
                .pageSize(notifications.getSize())
                .totalElements(notifications.getTotalElements())
                .totalPages(notifications.getTotalPages())
                .data(notifications.map(notificationMapper::toResponse).getContent())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UnreadCountResponse getMyUnreadCount() {
        return UnreadCountResponse.builder()
                .unreadCount(notificationRepository.countByRecipientUserIdAndReadStatusFalse(SecurityUtil.getCurrentUserId()))
                .build();
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Notification notification = notificationRepository
                .findByNotificationIdAndRecipientUserId(notificationId, currentUserId)
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_NOT_FOUND));

        if (!notification.isReadStatus()) {
            notification.setReadStatus(true);
            notification.setReadAt(LocalDateTime.now());
        }

        return notificationMapper.toResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public UnreadCountResponse markAllAsRead() {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        List<Notification> unreadNotifications = notificationRepository.findByRecipientUserIdAndReadStatusFalse(currentUserId);
        LocalDateTime now = LocalDateTime.now();
        unreadNotifications.forEach(notification -> {
            notification.setReadStatus(true);
            notification.setReadAt(now);
        });
        notificationRepository.saveAll(unreadNotifications);
        return UnreadCountResponse.builder().unreadCount(0).build();
    }

    @Override
    @Transactional
    public void deleteMyNotification(Long notificationId) {
        Integer currentUserId = SecurityUtil.getCurrentUserId();
        Notification notification = notificationRepository
                .findByNotificationIdAndRecipientUserId(notificationId, currentUserId)
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_NOT_FOUND));
        notificationRepository.delete(notification);
    }

    @Override
    @Transactional
    public int deleteAllMyNotifications() {
        return notificationRepository.deleteByRecipientUserId(SecurityUtil.getCurrentUserId());
    }

    private void dispatchSafely(Integer recipientUserId, NotificationCreateRequest request) {
        try {
            notificationDispatchService.persistAndPush(recipientUserId, request);
        } catch (RuntimeException exception) {
            log.error("Failed to persist or push notification recipientUserId={} type={}",
                    recipientUserId, request.getType(), exception);
        }
    }

    private Pageable createPageable(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }
}
