package com.example.studyroomreservation.service;

import com.example.studyroomreservation.model.SystemSetting;
import com.example.studyroomreservation.repository.SystemSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SystemSettingService {

    @Autowired
    private SystemSettingRepository systemSettingRepository;

    // 获取系统设置
    public String getSetting(String key, String defaultValue) {
        Optional<SystemSetting> setting = systemSettingRepository.findByKey(key);
        return setting.map(SystemSetting::getValue).orElse(defaultValue);
    }

    // 更新系统设置
    public void updateSetting(String key, String value, String description) {
        Optional<SystemSetting> existingSetting = systemSettingRepository.findByKey(key);
        if (existingSetting.isPresent()) {
            SystemSetting setting = existingSetting.get();
            setting.setValue(value);
            setting.setDescription(description);
            systemSettingRepository.save(setting);
        } else {
            SystemSetting setting = new SystemSetting();
            setting.setKey(key);
            setting.setValue(value);
            setting.setDescription(description);
            systemSettingRepository.save(setting);
        }
    }

    // 获取预约最小时长（分钟）
    public int getMinReservationDuration() {
        String value = getSetting("minReservationDuration", "30");
        return Integer.parseInt(value);
    }

    // 获取预约最大时长（分钟）
    public int getMaxReservationDuration() {
        String value = getSetting("maxReservationDuration", "360");
        return Integer.parseInt(value);
    }

    // 获取预约开始时间（HH:mm）
    public String getReservationStartTime() {
        return getSetting("reservationStartTime", "08:00");
    }

    // 获取预约结束时间（HH:mm）
    public String getReservationEndTime() {
        return getSetting("reservationEndTime", "22:00");
    }
}