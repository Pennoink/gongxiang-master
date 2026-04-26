package com.example.studyroomreservation.service;

import com.example.studyroomreservation.model.Seat;
import com.example.studyroomreservation.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 座位服务
 * 处理座位相关的业务逻辑
 */
@Service
public class SeatService {

    @Autowired
    private SeatRepository seatRepository;

    /**
     * 保存座位
     * @param seat 座位信息
     * @return 保存的座位信息
     */
    public Seat saveSeat(Seat seat) {
        return seatRepository.save(seat);
    }

    /**
     * 根据自习室ID获取座位列表
     * @param studyRoomId 自习室ID
     * @return 座位列表
     */
    public List<Seat> findByStudyRoomId(int studyRoomId) {
        return seatRepository.findByStudyRoomId(studyRoomId);
    }

    /**
     * 获取所有座位
     * @return 座位列表
     */
    public List<Seat> findAll() {
        return seatRepository.findAll();
    }

    /**
     * 根据ID查询座位
     * @param id 座位ID
     * @return 座位信息
     */
    public Seat findById(int id) {
        return seatRepository.findById(id).orElse(null);
    }

    /**
     * 根据ID删除座位
     * @param id 座位ID
     */
    public void deleteById(int id) {
        seatRepository.deleteById(id);
    }
    
    /**
     * 将所有座位状态设置为available
     */
    public void resetAllSeatsToAvailable() {
        List<Seat> seats = seatRepository.findAll();
        for (Seat seat : seats) {
            seat.setStatus("available");
            seatRepository.save(seat);
        }
    }
}