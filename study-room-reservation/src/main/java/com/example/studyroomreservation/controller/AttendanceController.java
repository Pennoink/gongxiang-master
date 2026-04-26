package com.example.studyroomreservation.controller;

import com.example.studyroomreservation.model.Attendance;
import com.example.studyroomreservation.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    // 签到
    @PostMapping("/checkin/{reservationId}")
    public Attendance checkIn(@PathVariable int reservationId) {
        return attendanceService.checkIn(reservationId);
    }

    // 签退
    @PostMapping("/checkout/{reservationId}")
    public Attendance checkOut(@PathVariable int reservationId) {
        return attendanceService.checkOut(reservationId);
    }

    // 根据预约ID获取签到记录
    @GetMapping("/reservation/{reservationId}")
    public Attendance getAttendanceByReservationId(@PathVariable int reservationId) {
        return attendanceService.findByReservationId(reservationId);
    }
}
