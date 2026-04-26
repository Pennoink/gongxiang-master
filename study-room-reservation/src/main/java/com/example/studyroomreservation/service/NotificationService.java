package com.example.studyroomreservation.service;

import com.example.studyroomreservation.model.Notification;
import com.example.studyroomreservation.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    // 创建通知
    public Notification createNotification(int userId, String title, String content, String type) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setRead(false);
        notification.setCreatedAt(new Date());
        return notificationRepository.save(notification);
    }

    // 获取用户的所有通知
    public List<Notification> getNotificationsByUserId(int userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // 获取用户的未读通知
    public List<Notification> getUnreadNotificationsByUserId(int userId) {
        return notificationRepository.findByUserIdAndIsReadOrderByCreatedAtDesc(userId, false);
    }

    // 标记通知为已读
    public void markAsRead(int notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }

    // 统计用户未读通知数量
    public long countUnreadNotifications(int userId) {
        return notificationRepository.countByUserIdAndIsRead(userId, false);
    }

    // 删除通知
    public void deleteNotification(int notificationId) {
        notificationRepository.deleteById(notificationId);
    }
}