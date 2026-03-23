package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@AutoConfigureTestDatabase
class RateLimiterTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testRateLimiting() throws InterruptedException {
        // Test public endpoint with IP-based rate limiting
        String publicUrl = "/api/public";

        // First 10 requests should succeed
        for (int i = 0; i < 10; i++) {
            ResponseEntity<String> response = restTemplate.getForEntity(publicUrl, String.class);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        }

        // 11th request should be rate limited
        ResponseEntity<String> response = restTemplate.getForEntity(publicUrl, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

        // Wait for bucket to leak
        Thread.sleep(1000);

        // Should work again after waiting
        response = restTemplate.getForEntity(publicUrl, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}