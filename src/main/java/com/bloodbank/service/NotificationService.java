package com.bloodbank.service;

import com.bloodbank.entity.Notification;

import java.util.List;

public interface NotificationService {
    Notification save(String title, String message, Notification.NotificationType type);
    List<Notification> findAll();
    List<Notification> findUnread();
    void markAsRead(Long id);
    void markAllAsRead();
    void delete(Long id);
    long countUnread();
    void checkAndCreateLowStockAlerts();
    void checkAndCreateEligibilityReminders();
}
