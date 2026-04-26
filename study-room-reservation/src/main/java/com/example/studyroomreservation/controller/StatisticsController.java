package com.example.studyroomreservation.controller;

import com.example.studyroomreservation.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    // 获取整体使用情况统计
    @GetMapping("/overall")
    public Map<String, Object> getOverallStatistics() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> statistics = statisticsService.getOverallStatistics();
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", statistics);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "获取统计数据失败: " + e.getMessage());
        }
        return response;
    }

    // 获取按日期的预约统计
    @GetMapping("/reservations/by-date")
    public Map<String, Object> getReservationStatisticsByDate(@RequestParam(defaultValue = "7") int days) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Map<String, Object>> statistics = statisticsService.getReservationStatisticsByDate(days);
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", statistics);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "获取统计数据失败: " + e.getMessage());
        }
        return response;
    }

    // 获取按自习室的使用统计
    @GetMapping("/room/usage")
    public Map<String, Object> getRoomUsageStatistics() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Map<String, Object>> statistics = statisticsService.getRoomUsageStatistics();
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", statistics);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "获取统计数据失败: " + e.getMessage());
        }
        return response;
    }

    // 获取用户的预约统计
    @GetMapping("/user/{userId}")
    public Map<String, Object> getUserStatistics(@PathVariable int userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> statistics = statisticsService.getUserStatistics(userId);
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", statistics);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("msg", "获取统计数据失败: " + e.getMessage());
        }
        return response;
    }
}