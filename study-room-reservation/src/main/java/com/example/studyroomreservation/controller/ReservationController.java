package com.example.studyroomreservation.controller;

import com.example.studyroomreservation.model.Reservation;
import com.example.studyroomreservation.model.User;
import com.example.studyroomreservation.model.Seat;
import com.example.studyroomreservation.service.ReservationService;
import com.example.studyroomreservation.service.UserService;
import com.example.studyroomreservation.service.SeatService;
import com.example.studyroomreservation.service.NotificationService;
import com.example.studyroomreservation.service.SystemSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;

/**
 * 预约控制器
 * 处理预约相关的HTTP请求
 */
@RestController
@RequestMapping("/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserService userService;

    @Autowired
    private SeatService seatService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private SystemSettingService systemSettingService;

    /**
     * 预约座位
     * @param reservationData 预约数据
     * @return 预约结果
     */
    @PostMapping
    public Map<String, Object> reserveSeat(@RequestBody Map<String, Object> reservationData) {
        Map<String, Object> response = new HashMap<>();
        Reservation reservation = new Reservation();
        
        try {
            // 验证必填字段
            if (reservationData.get("userId") == null || reservationData.get("seatId") == null ||
                reservationData.get("reservationDate") == null || reservationData.get("startTime") == null ||
                reservationData.get("endTime") == null) {
                response.put("code", 400);
                response.put("msg", "请填写完整的预约信息");
                return response;
            }
            
            // 获取用户ID并查询User对象
            String userIdStr = reservationData.get("userId").toString();
            if (userIdStr == null || userIdStr.trim().isEmpty()) {
                response.put("code", 400);
                response.put("msg", "用户ID不能为空");
                return response;
            }
            int userId = Integer.parseInt(userIdStr);
            User user = userService.findById(userId);
            if (user == null) {
                response.put("code", 404);
                response.put("msg", "用户不存在");
                return response;
            }
            // 设置用户ID和用户名
            reservation.setUserId(userId);
            reservation.setUserName(user.getUsername());
            
            // 获取座位ID并查询Seat对象
            String seatIdStr = reservationData.get("seatId").toString();
            if (seatIdStr == null || seatIdStr.trim().isEmpty()) {
                response.put("code", 400);
                response.put("msg", "座位ID不能为空");
                return response;
            }
            int seatId = Integer.parseInt(seatIdStr);
            Seat seat = seatService.findById(seatId);
            if (seat == null) {
                response.put("code", 404);
                response.put("msg", "座位不存在");
                return response;
            }
            if ("occupied".equals(seat.getStatus())) {
                response.put("code", 400);
                response.put("msg", "该座位已被预约");
                return response;
            }
            // 设置座位ID
            reservation.setSeatId(seatId);
            
            // 处理日期和时间
            String reservationDate = reservationData.get("reservationDate").toString();
            String startTimeStr = reservationData.get("startTime").toString();
            String endTimeStr = reservationData.get("endTime").toString();
            
            // 清理日期字符串 - 移除可能的时区信息和多余内容
            reservationDate = reservationDate.trim();
            if (reservationDate.contains("T")) {
                reservationDate = reservationDate.split("T")[0];
            }
            
            // 清理时间字符串 - 只保留 HH:mm 格式
            startTimeStr = startTimeStr.trim();
            if (startTimeStr.contains(" ")) {
                startTimeStr = startTimeStr.split(" ")[0];
            }
            if (startTimeStr.length() > 5) {
                startTimeStr = startTimeStr.substring(0, 5);
            }
            
            endTimeStr = endTimeStr.trim();
            if (endTimeStr.contains(" ")) {
                endTimeStr = endTimeStr.split(" ")[0];
            }
            if (endTimeStr.length() > 5) {
                endTimeStr = endTimeStr.substring(0, 5);
            }
            
            // 组合日期和时间
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date startTime = sdf.parse(reservationDate + " " + startTimeStr + ":00");
            Date endTime = sdf.parse(reservationDate + " " + endTimeStr + ":00");
            reservation.setStartTime(startTime);
            reservation.setEndTime(endTime);
            // 设置预约状态为active
            reservation.setStatus("active");
            
            // 验证预约时长
            long duration = (endTime.getTime() - startTime.getTime()) / (1000 * 60); // 转换为分钟
            int minDuration = systemSettingService.getMinReservationDuration();
            int maxDuration = systemSettingService.getMaxReservationDuration();
            if (duration < minDuration) {
                response.put("code", 400);
                response.put("msg", "预约时长不能少于" + minDuration + "分钟");
                return response;
            }
            if (duration > maxDuration) {
                response.put("code", 400);
                response.put("msg", "预约时长不能超过" + maxDuration + "分钟");
                return response;
            }
            
            // 验证预约时间范围
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
            String startHourMinute = timeFormat.format(startTime);
            String endHourMinute = timeFormat.format(endTime);
            String systemStart = systemSettingService.getReservationStartTime();
            String systemEnd = systemSettingService.getReservationEndTime();
            if (startHourMinute.compareTo(systemStart) < 0) {
                response.put("code", 400);
                response.put("msg", "预约开始时间不能早于" + systemStart);
                return response;
            }
            if (endHourMinute.compareTo(systemEnd) > 0) {
                response.put("code", 400);
                response.put("msg", "预约结束时间不能晚于" + systemEnd);
                return response;
            }
            
            // 检测预约冲突
            boolean conflict = reservationService.checkConflict(seatId, startTime, endTime);
            if (conflict) {
                response.put("code", 400);
                response.put("msg", "该时间段该座位已被预约，请选择其他时间段");
                return response;
            }
            
            // 更新座位状态为已预约
            seat.setStatus("occupied");
            seatService.saveSeat(seat);
            
            Reservation savedReservation = reservationService.saveReservation(reservation);
            
            // 创建预约成功通知
            String title = "预约成功";
            String content = "您已成功预约座位，预约时间：" + savedReservation.getStartTime() + " 至 " + savedReservation.getEndTime();
            notificationService.createNotification(userId, title, content, "reservation");
            
            response.put("code", 200);
            response.put("msg", "预约成功");
            response.put("data", savedReservation);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            response.put("code", 400);
            response.put("msg", "ID格式错误: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "预约失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 获取用户的预约列表
     * @param userId 用户ID
     * @return 预约列表
     */
    @GetMapping("/user/{userId}")
    public Map<String, Object> getReservationsByUser(@PathVariable int userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Reservation> reservations = reservationService.findByUserId(userId);
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", reservations);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "获取预约记录失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 取消预约
     * @param reservationId 预约ID
     * @return 取消结果
     */
    @DeleteMapping("/{reservationId}")
    public Map<String, Object> cancelReservation(@PathVariable int reservationId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 先获取预约记录
            Reservation reservation = reservationService.findById(reservationId);
            if (reservation != null) {
                // 更新座位状态为可用
                if (reservation.getSeatId() > 0) {
                    Seat seat = seatService.findById(reservation.getSeatId());
                    if (seat != null) {
                        seat.setStatus("available");
                        seatService.saveSeat(seat);
                    }
                } else if (reservation.getSeat() != null) {
                    Seat seat = reservation.getSeat();
                    seat.setStatus("available");
                    seatService.saveSeat(seat);
                }
                
                // 删除预约记录
                reservationService.cancelReservation(reservationId);
                response.put("code", 200);
                response.put("msg", "取消成功");
            } else {
                response.put("code", 404);
                response.put("msg", "预约不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "取消失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 获取所有预约（带筛选）
     * @param userId 用户ID
     * @param userName 用户名
     * @param roomId 自习室ID
     * @param seatId 座位ID
     * @param status 状态
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 预约列表
     */
    @GetMapping("/list")
    public Map<String, Object> getAllReservations(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) Integer seatId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Reservation> reservations = reservationService.findAll();
            
            // 多维度搜索筛选
            if (userId != null) {
                reservations = reservations.stream().filter(r -> r.getUserId() == userId).collect(java.util.stream.Collectors.toList());
            }
            if (userName != null && !userName.trim().isEmpty()) {
                reservations = reservations.stream()
                        .filter(r -> r.getUserName() != null && r.getUserName().toLowerCase().contains(userName.toLowerCase()))
                        .collect(java.util.stream.Collectors.toList());
            }
            if (roomId != null) {
                final int finalRoomId = roomId;
                reservations = reservations.stream()
                    .filter(r -> r.getSeat() != null && r.getSeat().getStudyRoom() != null && r.getSeat().getStudyRoom().getId() == finalRoomId)
                    .collect(java.util.stream.Collectors.toList());
            }
            if (seatId != null) {
                final int finalSeatId = seatId;
                reservations = reservations.stream().filter(r -> r.getSeatId() == finalSeatId).collect(java.util.stream.Collectors.toList());
            }
            if (status != null && !status.trim().isEmpty()) {
                final String finalStatus = status;
                reservations = reservations.stream().filter(r -> r.getStatus().equals(finalStatus)).collect(java.util.stream.Collectors.toList());
            }
            if (startDate != null && !startDate.trim().isEmpty()) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                final Date start = sdf.parse(startDate);
                reservations = reservations.stream()
                        .filter(r -> r.getStartTime() != null && r.getStartTime().after(start))
                        .collect(java.util.stream.Collectors.toList());
            }
            if (endDate != null && !endDate.trim().isEmpty()) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date end = sdf.parse(endDate);
                // 设置为当天的23:59:59
                java.util.Calendar calendar = java.util.Calendar.getInstance();
                calendar.setTime(end);
                calendar.set(java.util.Calendar.HOUR_OF_DAY, 23);
                calendar.set(java.util.Calendar.MINUTE, 59);
                calendar.set(java.util.Calendar.SECOND, 59);
                final Date finalEnd = calendar.getTime();
                reservations = reservations.stream()
                        .filter(r -> r.getStartTime() != null && r.getStartTime().before(finalEnd))
                        .collect(java.util.stream.Collectors.toList());
            }
            
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", reservations);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "获取预约记录失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 根据学生ID或学生姓名查询预约记录
     * @param userId 用户ID
     * @param userName 用户名
     * @return 预约列表
     */
    @GetMapping("/search")
    public Map<String, Object> searchReservations(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String userName) {
        Map<String, Object> response = new HashMap<>();
        List<Reservation> reservations;
        
        try {
            if (userId != null) {
                reservations = reservationService.findByUserId(userId);
            } else if (userName != null && !userName.trim().isEmpty()) {
                reservations = reservationService.findByUserName(userName);
            } else {
                reservations = reservationService.findAll();
            }
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", reservations);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "查询失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 预约续约
     * @param reservationId 预约ID
     * @param renewData 续约数据
     * @return 续约结果
     */
    @PutMapping("/renew/{reservationId}")
    public Map<String, Object> renewReservation(@PathVariable int reservationId, @RequestBody Map<String, Object> renewData) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 获取新的结束时间
            String newEndTimeStr = renewData.get("newEndTime").toString();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date newEndTime = sdf.parse(newEndTimeStr);
            
            // 找到预约记录
            Reservation reservation = reservationService.findById(reservationId);
            if (reservation == null) {
                response.put("code", 404);
                response.put("msg", "预约不存在");
                return response;
            }
            
            // 检查预约状态
            if (!"active".equals(reservation.getStatus())) {
                response.put("code", 400);
                response.put("msg", "只有正在进行的预约才能续约");
                return response;
            }
            
            // 更新结束时间
            reservation.setEndTime(newEndTime);
            reservationService.saveReservation(reservation);
            
            response.put("code", 200);
            response.put("msg", "续约成功");
            response.put("data", reservation);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "续约失败: " + e.getMessage());
        }
        return response;
    }
}