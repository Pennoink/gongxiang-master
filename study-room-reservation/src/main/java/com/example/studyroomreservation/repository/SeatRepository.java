package com.example.studyroomreservation.repository;

import com.example.studyroomreservation.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Integer> {
    // 根据自习室ID获取座位列表
    List<Seat> findByStudyRoomId(int studyRoomId);
    
    // 根据状态获取座位列表
    List<Seat> findByStatus(String status);
}