package com.bloodbank.repository;

import com.bloodbank.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByStatusOrderByCreatedAtDesc(Notification.NotificationStatus status);
    List<Notification> findAllByOrderByCreatedAtDesc();
    long countByStatus(Notification.NotificationStatus status);
    List<Notification> findByType(Notification.NotificationType type);
}
