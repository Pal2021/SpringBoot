package com.example.demo;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    private final Map<String, LeakyBucket> userBuckets = new ConcurrentHashMap<>();
    private final Map<String, RateLimitConfig> endpointConfigs = new ConcurrentHashMap<>();

    // Initialize with some default configurations
    public RateLimiterService() {
        endpointConfigs.put("/api/public", new RateLimitConfig(10, 2)); // 10 capacity, 2 req/sec
        endpointConfigs.put("/api/premium", new RateLimitConfig(100, 10)); // 100 capacity, 10 req/sec
        endpointConfigs.put("/api/admin", new RateLimitConfig(1000, 50)); // 1000 capacity, 50 req/sec
    }

    public boolean isAllowed(String endpoint, String identifier) {
        RateLimitConfig config = endpointConfigs.get(endpoint);
        if (config == null) {
            return true; // No rate limiting for this endpoint
        }

        String key = endpoint + ":" + identifier;
        LeakyBucket bucket = userBuckets.computeIfAbsent(key,
                k -> new LeakyBucket(config.getCapacity(), config.getLeakRatePerSecond()));

        return bucket.tryConsume();
    }

    public void addRateLimitConfig(String endpoint, int capacity, int leakRate) {
        endpointConfigs.put(endpoint, new RateLimitConfig(capacity, leakRate));
    }

    // Leaky Bucket Implementation
    private static class LeakyBucket {
        private final int capacity;
        private final long leakIntervalMs; // Time between leaks in milliseconds
        private double currentWater;
        private long lastLeakTimestamp;

        public LeakyBucket(int capacity, int leakRatePerSecond) {
            this.capacity = capacity;
            this.leakIntervalMs = 1000 / leakRatePerSecond;
            this.currentWater = 0;
            this.lastLeakTimestamp = System.currentTimeMillis();
        }

        public synchronized boolean tryConsume() {
            leakWater();

            if (currentWater < capacity) {
                currentWater++;
                return true;
            }
            return false;
        }

        private void leakWater() {
            long currentTime = System.currentTimeMillis();
            long timeElapsed = currentTime - lastLeakTimestamp;

            double waterToLeak = timeElapsed / (double) leakIntervalMs;
            if (waterToLeak > 0) {
                currentWater = Math.max(0, currentWater - waterToLeak);
                lastLeakTimestamp = currentTime;
            }
        }
    }

    // Configuration class
    private static class RateLimitConfig {
        private final int capacity;
        private final int leakRatePerSecond;

        public RateLimitConfig(int capacity, int leakRatePerSecond) {
            this.capacity = capacity;
            this.leakRatePerSecond = leakRatePerSecond;
        }

        public int getCapacity() { return capacity; }
        public int getLeakRatePerSecond() { return leakRatePerSecond; }
    }
}