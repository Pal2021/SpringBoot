package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    private static final Logger logger = LoggerFactory.getLogger(ApiController.class);

    @Autowired
    private RateLimiterService rateLimiterService;

    // Public API - strict rate limiting
    @GetMapping("/public")
    @RateLimited(endpoint = "/api/public", identifier = "ip")
    public ResponseEntity<String> publicEndpoint() {
        logger.info("Public endpoint accessed");
        return ResponseEntity.ok("Public API Response - " + System.currentTimeMillis());
    }

    // Premium API - higher limits
    @GetMapping("/premium")
    @RateLimited(endpoint = "/api/premium", identifier = "user")
    public ResponseEntity<String> premiumEndpoint() {
        logger.info("Premium endpoint accessed");
        return ResponseEntity.ok("Premium API Response - " + System.currentTimeMillis());
    }

    // Admin API - very high limits
    @GetMapping("/admin")
    @RateLimited(endpoint = "/api/admin", identifier = "user")
    public ResponseEntity<String> adminEndpoint() {
        logger.info("Admin endpoint accessed");
        return ResponseEntity.ok("Admin API Response - " + System.currentTimeMillis());
    }

    // Dynamic rate limiting example
    @PostMapping("/custom")
    public ResponseEntity<String> customEndpoint(@RequestParam int requestsPerMinute) {
        String endpoint = "/api/custom";
        String identifier = "ip";

        // Create dynamic configuration
        rateLimiterService.addRateLimitConfig(endpoint, requestsPerMinute, requestsPerMinute/60);

        if (rateLimiterService.isAllowed(endpoint, identifier)) {
            return ResponseEntity.ok("Custom endpoint - Request allowed");
        } else {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Rate limit exceeded for custom endpoint");
        }
    }

    // No rate limiting
    @GetMapping("/unlimited")
    public ResponseEntity<String> unlimitedEndpoint() {
        return ResponseEntity.ok("Unlimited API - No rate limiting");
    }
}