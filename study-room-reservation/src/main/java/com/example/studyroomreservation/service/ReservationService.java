package com.example.studyroomreservation.service;

import com.example.studyroomreservation.model.Reservation;
import com.example.studyroomreservation.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 预约服务
 * 处理预约相关的业务逻辑
 */
@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    /**
     * 保存预约记录
     * @param reservation 预约信息
     * @return 保存的预约信息
     */
    public Reservation saveReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    /**
     * 根据用户ID获取预约记录
     * @param userId 用户ID
     * @return 预约列表
     */
    public List<Reservation> findByUserId(Integer userId) {
        if (userId == null) {
            return new java.util.ArrayList<>();
        }
        return reservationRepository.findByUserId(userId);
    }
    
    /**
     * 根据用户ID获取预约记录（重载方法，处理int类型）
     * @param userId 用户ID
     * @return 预约列表
     */
    public List<Reservation> findByUserId(int userId) {
        return findByUserId(Integer.valueOf(userId));
    }

    /**
     * 根据用户姓名获取预约记录
     * @param userName 用户名
     * @return 预约列表
     */
    public List<Reservation> findByUserName(String userName) {
        return reservationRepository.findByUserName(userName);
    }

    /**
     * 根据ID获取预约记录
     * @param id 预约ID
     * @return 预约信息
     */
    public Reservation findById(int id) {
        return reservationRepository.findById(id).orElse(null);
    }

    /**
     * 取消预约
     * @param reservationId 预约ID
     */
    public void cancelReservation(int reservationId) {
        reservationRepository.deleteById(reservationId);
    }

    /**
     * 获取所有预约记录
     * @return 预约列表
     */
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    /**
     * 检测预约冲突
     * @param seatId 座位ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 是否存在冲突
     */
    public boolean checkConflict(int seatId, java.util.Date startTime, java.util.Date endTime) {
        List<Reservation> conflicts = reservationRepository.findBySeatIdAndStatusAndEndTimeAfterAndStartTimeBefore(
                seatId, "active", startTime, endTime);
        return !conflicts.isEmpty();
    }
}