package com.example.studyroomreservation.controller;

import com.example.studyroomreservation.model.StudyRoom;
import com.example.studyroomreservation.service.StudyRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/studyRoom")
public class StudyRoomController {

    @Autowired
    private StudyRoomService studyRoomService;

    @PostMapping
    public StudyRoom addStudyRoom(@RequestBody StudyRoom studyRoom) {
        return studyRoomService.saveRoom(studyRoom);
    }

    @GetMapping("/{id}")
    public StudyRoom getStudyRoomById(@PathVariable int id) {
        return studyRoomService.findById(id);
    }

    @GetMapping("/list")
    public Map<String, Object> getAllStudyRooms(@RequestParam(required = false) String name) {
        Map<String, Object> response = new HashMap<>();
        List<StudyRoom> rooms = studyRoomService.findAll();
        if (name != null && !name.trim().isEmpty()) {
            rooms = rooms.stream()
                .filter(room -> room.getName() != null && room.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
        }
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", rooms);
        return response;
    }

    @PutMapping
    public StudyRoom updateStudyRoom(@RequestBody StudyRoom studyRoom) {
        return studyRoomService.saveRoom(studyRoom);
    }

    @DeleteMapping("/{id}")
    public void deleteStudyRoom(@PathVariable int id) {
        studyRoomService.deleteById(id);
    }

    // 获取自习室使用情况
    @GetMapping("/usage")
    public Map<String, Object> getRoomUsage() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> usageData = studyRoomService.getRoomUsage();
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", usageData);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "获取使用情况失败: " + e.getMessage());
        }
        return response;
    }
}