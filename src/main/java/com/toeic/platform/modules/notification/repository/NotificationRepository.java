package com.toeic.platform.modules.notification.repository;

import com.toeic.platform.modules.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByRecipientUserId(Integer recipientUserId, Pageable pageable);

    Page<Notification> findByRecipientUserIdAndReadStatusFalse(Integer recipientUserId, Pageable pageable);

    Optional<Notification> findByNotificationIdAndRecipientUserId(Long notificationId, Integer recipientUserId);

    List<Notification> findByRecipientUserIdAndReadStatusFalse(Integer recipientUserId);

    long countByRecipientUserIdAndReadStatusFalse(Integer recipientUserId);

    @Modifying
    @Query("delete from Notification notification where notification.recipient.userId = :recipientUserId")
    int deleteByRecipientUserId(@Param("recipientUserId") Integer recipientUserId);
}
