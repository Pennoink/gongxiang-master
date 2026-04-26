package com.example.studyroomreservation.controller;

import com.example.studyroomreservation.service.SystemSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/system/setting")
public class SystemSettingController {

    @Autowired
    private SystemSettingService systemSettingService;

    // 获取系统设置
    @GetMapping
    public Map<String, Object> getSystemSettings() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> settings = new HashMap<>();
            settings.put("minReservationDuration", systemSettingService.getMinReservationDuration());
            settings.put("maxReservationDuration", systemSettingService.getMaxReservationDuration());
            settings.put("reservationStartTime", systemSettingService.getReservationStartTime());
            settings.put("reservationEndTime", systemSettingService.getReservationEndTime());
            
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", settings);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "获取系统设置失败: " + e.getMessage());
        }
        return response;
    }

    // 更新系统设置
    @PutMapping
    public Map<String, Object> updateSystemSettings(@RequestBody Map<String, Object> settingsData) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (settingsData.containsKey("minReservationDuration")) {
                systemSettingService.updateSetting(
                        "minReservationDuration", 
                        settingsData.get("minReservationDuration").toString(),
                        "预约最小时长（分钟）"
                );
            }
            if (settingsData.containsKey("maxReservationDuration")) {
                systemSettingService.updateSetting(
                        "maxReservationDuration", 
                        settingsData.get("maxReservationDuration").toString(),
                        "预约最大时长（分钟）"
                );
            }
            if (settingsData.containsKey("reservationStartTime")) {
                systemSettingService.updateSetting(
                        "reservationStartTime", 
                        settingsData.get("reservationStartTime").toString(),
                        "预约开始时间（HH:mm）"
                );
            }
            if (settingsData.containsKey("reservationEndTime")) {
                systemSettingService.updateSetting(
                        "reservationEndTime", 
                        settingsData.get("reservationEndTime").toString(),
                        "预约结束时间（HH:mm）"
                );
            }
            
            response.put("code", 200);
            response.put("msg", "系统设置更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "更新系统设置失败: " + e.getMessage());
        }
        return response;
    }
}