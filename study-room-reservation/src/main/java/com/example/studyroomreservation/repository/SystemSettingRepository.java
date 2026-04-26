package com.example.studyroomreservation.repository;

import com.example.studyroomreservation.model.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SystemSettingRepository extends JpaRepository<SystemSetting, Integer> {
    // 根据key查找系统设置
    Optional<SystemSetting> findByKey(String key);
}