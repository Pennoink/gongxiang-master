package com.example.studyroomreservation.repository;

import com.example.studyroomreservation.model.StudyRoom;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyRoomRepository extends JpaRepository<StudyRoom, Integer> {
    // 自定义查询方法（可选）
    StudyRoom findByName(String name);
}