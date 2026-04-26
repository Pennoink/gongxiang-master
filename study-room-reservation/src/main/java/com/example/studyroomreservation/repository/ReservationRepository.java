package com.example.studyroomreservation.repository;

import com.example.studyroomreservation.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Integer> {
    // 根据用户ID查找预约记录
    List<Reservation> findByUserId(Integer userId);

    // 根据用户姓名查找预约记录
    List<Reservation> findByUserName(String userName);

    // 根据座位ID查找预约记录
    List<Reservation> findBySeatId(Integer seatId);

    // 根据状态查找预约记录
    List<Reservation> findByStatus(String status);

    // 检测预约冲突
    List<Reservation> findBySeatIdAndStatusAndEndTimeAfterAndStartTimeBefore(Integer seatId, String status, java.util.Date startTime, java.util.Date endTime);
}