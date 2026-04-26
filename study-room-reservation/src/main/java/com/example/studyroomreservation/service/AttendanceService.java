package com.example.studyroomreservation.service;

import com.example.studyroomreservation.model.Attendance;
import com.example.studyroomreservation.model.Reservation;
import com.example.studyroomreservation.repository.AttendanceRepository;
import com.example.studyroomreservation.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    // 签到
    public Attendance checkIn(int reservationId) {
        // 查找预约记录
        Reservation reservation = reservationRepository.findById(reservationId).orElse(null);
        if (reservation == null) {
            return null;
        }

        // 查找是否已经签到
        Attendance attendance = attendanceRepository.findByReservationId(reservationId);
        if (attendance == null) {
            attendance = new Attendance();
            attendance.setReservation(reservation);
        }

        // 设置签到时间
        attendance.setCheck_in_time(new Date());
        return attendanceRepository.save(attendance);
    }

    // 签退
    public Attendance checkOut(int reservationId) {
        // 查找签到记录
        Attendance attendance = attendanceRepository.findByReservationId(reservationId);
        if (attendance == null) {
            return null;
        }

        // 设置签退时间
        attendance.setCheck_out_time(new Date());
        return attendanceRepository.save(attendance);
    }

    // 根据预约ID获取签到记录
    public Attendance findByReservationId(int reservationId) {
        return attendanceRepository.findByReservationId(reservationId);
    }
}
