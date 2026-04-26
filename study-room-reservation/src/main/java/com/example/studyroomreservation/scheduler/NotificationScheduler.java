package com.example.studyroomreservation.scheduler;

import com.example.studyroomreservation.model.Reservation;
import com.example.studyroomreservation.repository.ReservationRepository;
import com.example.studyroomreservation.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class NotificationScheduler {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private NotificationService notificationService;

    // 每10分钟检查一次即将到期的预约
    @Scheduled(fixedRate = 600000)
    public void checkUpcomingReservations() {
        System.out.println("Checking upcoming reservations at " + new Date());
        
        // 获取所有活跃的预约
        List<Reservation> activeReservations = reservationRepository.findByStatus("active");
        
        Date now = new Date();
        long thirtyMinutesInMillis = 30 * 60 * 1000;
        
        for (Reservation reservation : activeReservations) {
            // 检查是否在30分钟内到期
            if (reservation.getEndTime() != null && reservation.getEndTime().getTime() - now.getTime() <= thirtyMinutesInMillis && reservation.getEndTime().getTime() > now.getTime()) {
                // 创建预约即将到期通知
                String title = "预约即将到期";
                String content = "您的预约将在30分钟后到期，请及时续约或离开座位。预约时间：" + reservation.getStartTime() + " 至 " + reservation.getEndTime();
                notificationService.createNotification(reservation.getUserId(), title, content, "reservation");
                
                System.out.println("Sent notification for reservation " + reservation.getId() + " which will expire soon");
            }
        }
    }
}