package com.productivity_tracker.health_data_api.controller;

import com.productivity_tracker.health_data_api.model.Days;
import com.productivity_tracker.health_data_api.repository.DaysRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
public class HealthController {

    @Autowired
    private DaysRepository daysRepository;

    @PostMapping("/set/health-data")
    public void set_health_data(@RequestBody Map<String, Object> payload) {
        // Extract steps
        Map<String, Object> stepsJson = (Map<String, Object>) payload.get("steps");
        Map<String, Object> sleepJson = (Map<String, Object>) payload.get("sleep");

        // Parse steps
        List<Map<String, Object>> stepsRecords = (List<Map<String, Object>>) stepsJson.get("records");
        int totalSteps = 0;
        for (Map<String, Object> record : stepsRecords) {
            totalSteps += ((Number) record.get("count")).intValue();
        }

        // Parse sleep
        List<Map<String, Object>> sleepRecords = (List<Map<String, Object>>) sleepJson.get("records");
        double totalSleep = 0;
        long firstTimestamp = 0;
        for (Map<String, Object> record : sleepRecords) {
            long start = ((Number) record.get("startTime")).longValue();
            long end = ((Number) record.get("endTime")).longValue();
            totalSleep += (end - start) / (1000.0 * 60 * 60);
            if (firstTimestamp == 0) firstTimestamp = start;
        }

        // Get date from timestamp
        String date = Instant.ofEpochMilli(firstTimestamp)
                .atOffset(ZoneOffset.UTC)
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        // Save to database
        Days days = new Days(date, totalSteps, Math.round(totalSleep * 100.0) / 100.0, 0.0);
        daysRepository.save(days);
    }
}