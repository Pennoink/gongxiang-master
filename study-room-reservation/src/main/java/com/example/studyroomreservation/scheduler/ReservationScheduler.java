package com.example.studyroomreservation.scheduler;

import com.example.studyroomreservation.model.Reservation;
import com.example.studyroomreservation.model.Seat;
import com.example.studyroomreservation.repository.ReservationRepository;
import com.example.studyroomreservation.repository.SeatRepository;
import com.example.studyroomreservation.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class ReservationScheduler {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private AttendanceService attendanceService;

    // 每5分钟检查一次
    @Scheduled(fixedRate = 300000)
    public void checkReservationStatus() {
        System.out.println("Checking reservation status at " + new Date());
        
        // 获取所有活跃的预约
        List<Reservation> activeReservations = reservationRepository.findByStatus("active");
        
        Date now = new Date();
        long tenMinutesInMillis = 10 * 60 * 1000;
        
        for (Reservation reservation : activeReservations) {
            // 检查是否已超过结束时间10分钟
            if (reservation.getEndTime() != null && now.getTime() - reservation.getEndTime().getTime() > tenMinutesInMillis) {
                // 自动签退
                try {
                    attendanceService.checkOut(reservation.getId());
                    System.out.println("Auto checked out for reservation " + reservation.getId());
                } catch (Exception e) {
                    System.out.println("Failed to auto check out for reservation " + reservation.getId() + ": " + e.getMessage());
                }
                
                // 更新预约状态为ended
                reservation.setStatus("ended");
                reservationRepository.save(reservation);
                
                // 将座位状态改回available
                Seat seat = seatRepository.findById(reservation.getSeatId()).orElse(null);
                if (seat != null) {
                    seat.setStatus("available");
                    seatRepository.save(seat);
                }
                
                System.out.println("Reservation " + reservation.getId() + " has ended and seat " + reservation.getSeatId() + " is now available");
            }
        }
    }
}