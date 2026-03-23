package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class RateLimiterApplication {

	public static void main(String[] args) {
		SpringApplication.run(RateLimiterApplication.class, args);
	}

	@Bean
	public CommandLineRunner demo(RateLimiterService rateLimiterService) {
		return args -> {
			System.out.println("Rate Limiter Application Started!");
			System.out.println("Available endpoints:");
			System.out.println("  GET /api/public - Rate limited (10 req/min) by IP");
			System.out.println("  GET /api/premium - Rate limited (100 req/min) by user");
			System.out.println("  GET /api/admin - Rate limited (1000 req/min) by user");
			System.out.println("  GET /api/unlimited - No rate limiting");
			System.out.println("  POST /api/custom?requestsPerMinute=50 - Custom rate limiting");
		};
	}
}