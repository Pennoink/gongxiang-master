package com.example.studyroomreservation.repository;

import com.example.studyroomreservation.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {
    Attendance findByReservationId(int reservationId);
}
