package com.example.studyroomreservation.repository;

import com.example.studyroomreservation.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    // 根据用户ID查找通知
    List<Notification> findByUserIdOrderByCreatedAtDesc(Integer userId);

    // 根据用户ID和是否已读查找通知
    List<Notification> findByUserIdAndIsReadOrderByCreatedAtDesc(Integer userId, boolean isRead);

    // 统计用户未读通知数量
    long countByUserIdAndIsRead(Integer userId, boolean isRead);
}