package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/monitoring")
public class MonitoringController {

    @Autowired
    private RateLimiterService rateLimiterService;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getRateLimitStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("timestamp", System.currentTimeMillis());
        stats.put("activeBuckets", "Implemented in actual implementation");
        stats.put("status", "Rate limiter is active");

        return ResponseEntity.ok(stats);
    }
}