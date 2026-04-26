package com.example.studyroomreservation.service;

import com.example.studyroomreservation.model.StudyRoom;
import com.example.studyroomreservation.model.Seat;
import com.example.studyroomreservation.repository.StudyRoomRepository;
import com.example.studyroomreservation.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 自习室服务
 * 处理自习室相关的业务逻辑
 */
@Service
public class StudyRoomService {

    @Autowired
    private StudyRoomRepository studyRoomRepository;

    @Autowired
    private SeatRepository seatRepository;

    /**
     * 根据名称查找自习室
     * @param name 自习室名称
     * @return 自习室信息
     */
    public StudyRoom findByName(String name) {
        return studyRoomRepository.findByName(name);
    }

    /**
     * 根据ID查找自习室
     * @param id 自习室ID
     * @return 自习室信息
     */
    public StudyRoom findById(int id) {
        return studyRoomRepository.findById(id).orElse(null);
    }

    /**
     * 保存自习室
     * @param studyRoom 自习室信息
     * @return 保存的自习室信息
     */
    public StudyRoom saveRoom(StudyRoom studyRoom) {
        return studyRoomRepository.save(studyRoom);
    }

    /**
     * 获取所有自习室
     * @return 自习室列表
     */
    public List<StudyRoom> findAll() {
        return studyRoomRepository.findAll();
    }

    /**
     * 根据ID删除自习室
     * @param id 自习室ID
     */
    public void deleteById(int id) {
        studyRoomRepository.deleteById(id);
    }

    /**
     * 获取自习室使用情况
     * @return 自习室使用情况映射
     */
    public Map<String, Object> getRoomUsage() {
        Map<String, Object> usageMap = new HashMap<>();
        List<StudyRoom> rooms = studyRoomRepository.findAll();
        
        for (StudyRoom room : rooms) {
            List<Seat> seats = seatRepository.findByStudyRoomId(room.getId());
            int totalSeats = seats.size();
            int availableSeats = (int) seats.stream().filter(seat -> "available".equals(seat.getStatus())).count();
            int occupiedSeats = totalSeats - availableSeats;
            double occupancyRate = totalSeats > 0 ? (double) occupiedSeats / totalSeats * 100 : 0;
            
            Map<String, Object> roomUsage = new HashMap<>();
            roomUsage.put("totalSeats", totalSeats);
            roomUsage.put("availableSeats", availableSeats);
            roomUsage.put("occupiedSeats", occupiedSeats);
            roomUsage.put("occupancyRate", Math.round(occupancyRate * 100) / 100.0);
            
            usageMap.put(String.valueOf(room.getId()), roomUsage);
        }
        
        return usageMap;
    }
}