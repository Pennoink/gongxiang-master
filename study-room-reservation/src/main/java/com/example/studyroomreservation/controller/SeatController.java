package com.example.studyroomreservation.controller;

import com.example.studyroomreservation.model.Seat;
import com.example.studyroomreservation.model.StudyRoom;
import com.example.studyroomreservation.service.SeatService;
import com.example.studyroomreservation.service.StudyRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/seat")
public class SeatController {

    @Autowired
    private SeatService seatService;

    @Autowired
    private StudyRoomService studyRoomService;

    @PostMapping
    public Seat addSeat(@RequestBody Seat seat) {
        return seatService.saveSeat(seat);
    }

    @GetMapping("/room/{roomId}")
    public Map<String, Object> getSeatsByRoomId(@PathVariable int roomId) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", seatService.findByStudyRoomId(roomId));
        return response;
    }

    @GetMapping("/list")
    public Map<String, Object> getAllSeats(@RequestParam(required = false) Integer roomId, @RequestParam(required = false) String status) {
        Map<String, Object> response = new HashMap<>();
        List<Seat> seats;
        
        if (roomId != null) {
            seats = seatService.findByStudyRoomId(roomId);
        } else {
            seats = seatService.findAll();
        }
        
        if (status != null && !status.trim().isEmpty()) {
            seats = seats.stream()
                .filter(seat -> seat.getStatus() != null && seat.getStatus().equals(status))
                .collect(Collectors.toList());
        }
        
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", seats);
        return response;
    }

    @GetMapping("/{id}")
    public Seat getSeatById(@PathVariable int id) {
        return seatService.findById(id);
    }

    @PutMapping
    public Seat updateSeat(@RequestBody Seat seat) {
        return seatService.saveSeat(seat);
    }

    @DeleteMapping("/{id}")
    public void deleteSeat(@PathVariable int id) {
        seatService.deleteById(id);
    }
    
    /**
     * 将所有座位状态设置为available
     * @return 操作结果
     */
    @PostMapping("/resetAll")
    public Map<String, Object> resetAllSeats() {
        Map<String, Object> response = new HashMap<>();
        try {
            seatService.resetAllSeatsToAvailable();
            response.put("code", 200);
            response.put("msg", "所有座位状态已重置为可预约");
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "重置座位状态失败: " + e.getMessage());
        }
        return response;
    }
}