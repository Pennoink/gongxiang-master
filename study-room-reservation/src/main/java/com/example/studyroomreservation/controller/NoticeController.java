package com.example.studyroomreservation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/system/notice")
public class NoticeController {

    @GetMapping("/listTop")
    public Map<String, Object> listTop() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", new ArrayList<>());
        response.put("unreadCount", 0);
        return response;
    }

    @PutMapping("/markRead/{noticeId}")
    public Map<String, Object> markRead(@PathVariable int noticeId) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        return response;
    }

    @PutMapping("/markReadAll")
    public Map<String, Object> markReadAll(@RequestBody Map<String, String> data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        return response;
    }

    @GetMapping("/{noticeId}")
    public Map<String, Object> getNotice(@PathVariable int noticeId) {
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> notice = new HashMap<>();
        notice.put("noticeId", noticeId);
        notice.put("noticeTitle", "通知标题");
        notice.put("noticeContent", "通知内容");
        notice.put("noticeType", "1");
        notice.put("createTime", new Date());
        notice.put("isRead", false);
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", notice);
        return response;
    }
}
