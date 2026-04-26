package com.example.studyroomreservation.controller;

import com.example.studyroomreservation.model.Notification;
import com.example.studyroomreservation.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // 获取用户的所有通知
    @GetMapping("/user/{userId}")
    public Map<String, Object> getNotificationsByUserId(@PathVariable int userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Notification> notifications = notificationService.getNotificationsByUserId(userId);
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", notifications);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "获取通知失败: " + e.getMessage());
        }
        return response;
    }

    // 获取用户的未读通知
    @GetMapping("/user/{userId}/unread")
    public Map<String, Object> getUnreadNotificationsByUserId(@PathVariable int userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Notification> notifications = notificationService.getUnreadNotificationsByUserId(userId);
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", notifications);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "获取未读通知失败: " + e.getMessage());
        }
        return response;
    }

    // 标记通知为已读
    @PutMapping("/read/{notificationId}")
    public Map<String, Object> markAsRead(@PathVariable int notificationId) {
        Map<String, Object> response = new HashMap<>();
        try {
            notificationService.markAsRead(notificationId);
            response.put("code", 200);
            response.put("msg", "标记成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "标记失败: " + e.getMessage());
        }
        return response;
    }

    // 统计用户未读通知数量
    @GetMapping("/user/{userId}/unread/count")
    public Map<String, Object> countUnreadNotifications(@PathVariable int userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            long count = notificationService.countUnreadNotifications(userId);
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", count);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "统计失败: " + e.getMessage());
        }
        return response;
    }

    // 删除通知
    @DeleteMapping("/{notificationId}")
    public Map<String, Object> deleteNotification(@PathVariable int notificationId) {
        Map<String, Object> response = new HashMap<>();
        try {
            notificationService.deleteNotification(notificationId);
            response.put("code", 200);
            response.put("msg", "删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "删除失败: " + e.getMessage());
        }
        return response;
    }
}