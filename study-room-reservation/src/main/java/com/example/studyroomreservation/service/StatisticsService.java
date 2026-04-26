package com.example.studyroomreservation.service;

import com.example.studyroomreservation.model.Reservation;
import com.example.studyroomreservation.model.Attendance;
import com.example.studyroomreservation.model.Seat;
import com.example.studyroomreservation.repository.ReservationRepository;
import com.example.studyroomreservation.repository.AttendanceRepository;
import com.example.studyroomreservation.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计服务
 * 处理统计相关的业务逻辑
 */
@Service
public class StatisticsService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private SeatRepository seatRepository;

    /**
     * 获取整体使用情况统计
     * @return 整体统计数据
     */
    public Map<String, Object> getOverallStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总预约数
        long totalReservations = reservationRepository.count();
        statistics.put("totalReservations", totalReservations);
        
        // 活跃预约数
        long activeReservations = reservationRepository.findByStatus("active").size();
        statistics.put("activeReservations", activeReservations);
        
        // 已结束预约数
        long endedReservations = reservationRepository.findByStatus("ended").size();
        statistics.put("endedReservations", endedReservations);
        
        // 总座位数
        long totalSeats = seatRepository.count();
        statistics.put("totalSeats", totalSeats);
        
        // 可用座位数
        long availableSeats = seatRepository.findByStatus("available").size();
        statistics.put("availableSeats", availableSeats);
        
        // 占用座位数
        long occupiedSeats = seatRepository.findByStatus("occupied").size();
        statistics.put("occupiedSeats", occupiedSeats);
        
        // 占用率
        double occupancyRate = totalSeats > 0 ? (double) occupiedSeats / totalSeats * 100 : 0;
        statistics.put("occupancyRate", Math.round(occupancyRate * 100) / 100.0);
        
        // 签到率
        long totalCheckins = attendanceRepository.count();
        double checkinRate = totalReservations > 0 ? (double) totalCheckins / totalReservations * 100 : 0;
        statistics.put("checkinRate", Math.round(checkinRate * 100) / 100.0);
        
        return statistics;
    }

    /**
     * 获取按日期的预约统计
     * @param days 统计天数
     * @return 按日期的预约统计数据
     */
    public List<Map<String, Object>> getReservationStatisticsByDate(int days) {
        List<Map<String, Object>> statistics = new ArrayList<>();
        
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -days + 1);
        
        for (int i = 0; i < days; i++) {
            Date date = calendar.getTime();
            calendar.add(Calendar.DAY_OF_YEAR, 1);
            
            // 计算当天的开始和结束时间
            Calendar startCal = Calendar.getInstance();
            startCal.setTime(date);
            startCal.set(Calendar.HOUR_OF_DAY, 0);
            startCal.set(Calendar.MINUTE, 0);
            startCal.set(Calendar.SECOND, 0);
            Date startOfDay = startCal.getTime();
            
            Calendar endCal = Calendar.getInstance();
            endCal.setTime(date);
            endCal.set(Calendar.HOUR_OF_DAY, 23);
            endCal.set(Calendar.MINUTE, 59);
            endCal.set(Calendar.SECOND, 59);
            Date endOfDay = endCal.getTime();
            
            // 查询当天的预约数
            List<Reservation> reservations = reservationRepository.findAll();
            long count = reservations.stream()
                .filter(reservation -> {
                    Date resDate = reservation.getStartTime();
                    return resDate != null && resDate.after(startOfDay) && resDate.before(endOfDay);
                })
                .count();
            
            Map<String, Object> dayStats = new HashMap<>();
            dayStats.put("date", new java.sql.Date(date.getTime()));
            dayStats.put("count", count);
            statistics.add(dayStats);
        }
        
        return statistics;
    }

    /**
     * 获取按自习室的使用统计
     * @return 自习室使用统计数据
     */
    public List<Map<String, Object>> getRoomUsageStatistics() {
        List<Map<String, Object>> statistics = new ArrayList<>();
        
        List<Seat> seats = seatRepository.findAll();
        Map<Integer, List<Seat>> seatsByRoom = seats.stream()
            .filter(seat -> seat.getStudyRoom() != null)
            .collect(Collectors.groupingBy(seat -> seat.getStudyRoom().getId()));
        
        for (Map.Entry<Integer, List<Seat>> entry : seatsByRoom.entrySet()) {
            int roomId = entry.getKey();
            List<Seat> roomSeats = entry.getValue();
            
            int totalSeats = roomSeats.size();
            int occupiedSeats = (int) roomSeats.stream()
                .filter(seat -> "occupied".equals(seat.getStatus()))
                .count();
            double occupancyRate = totalSeats > 0 ? (double) occupiedSeats / totalSeats * 100 : 0;
            
            // 查询该自习室的预约数
            List<Reservation> reservations = reservationRepository.findAll();
            long reservationCount = reservations.stream()
                .filter(reservation -> 
                    roomSeats.stream().anyMatch(seat -> seat.getId() == reservation.getSeatId()))
                .count();
            
            Map<String, Object> roomStats = new HashMap<>();
            roomStats.put("roomId", roomId);
            roomStats.put("totalSeats", totalSeats);
            roomStats.put("occupiedSeats", occupiedSeats);
            roomStats.put("occupancyRate", Math.round(occupancyRate * 100) / 100.0);
            roomStats.put("reservationCount", reservationCount);
            statistics.add(roomStats);
        }
        
        return statistics;
    }

    /**
     * 获取用户的预约统计
     * @param userId 用户ID
     * @return 用户统计数据
     */
    public Map<String, Object> getUserStatistics(int userId) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总预约数
        List<Reservation> userReservations = reservationRepository.findByUserId(userId);
        statistics.put("totalReservations", userReservations.size());
        
        // 活跃预约数
        long activeReservations = userReservations.stream()
            .filter(reservation -> "active".equals(reservation.getStatus()))
            .count();
        statistics.put("activeReservations", activeReservations);
        
        // 已结束预约数
        long endedReservations = userReservations.stream()
            .filter(reservation -> "ended".equals(reservation.getStatus()))
            .count();
        statistics.put("endedReservations", endedReservations);
        
        // 签到率
        long checkins = attendanceRepository.findAll().stream()
            .filter(attendance -> {
                Reservation reservation = attendance.getReservation();
                return reservation != null && reservation.getUserId() == userId;
            })
            .count();
        double checkinRate = userReservations.size() > 0 ? (double) checkins / userReservations.size() * 100 : 0;
        statistics.put("checkinRate", Math.round(checkinRate * 100) / 100.0);
        
        return statistics;
    }
}