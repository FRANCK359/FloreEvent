package com.location.event.service;

import com.location.event.entity.Notification;
import com.location.event.entity.User;
import java.util.List;

public interface NotificationService {
    Notification create(User user, String title, String message, String type);
    List<Notification> getByUser(User user);
    List<Notification> getUnreadByUser(User user);
    long countUnread(User user);
    void markAsRead(Long id);
    void markAllAsRead(User user);
}