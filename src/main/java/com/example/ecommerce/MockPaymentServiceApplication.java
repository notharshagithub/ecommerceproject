package com.example.ecommerce;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Mock Payment Service - Simulates external payment gateway
 * Run this on port 8081 to test payment flow without Razorpay
 * 
 * To run: Uncomment @SpringBootApplication and run as separate application
 */
// @SpringBootApplication
@EnableAsync
@EnableScheduling
@Slf4j
public class MockPaymentServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(MockPaymentServiceApplication.class);
        app.setAdditionalProfiles("mock-payment");
        Map<String, Object> props = new HashMap<>();
        props.put("server.port", "8081");
        props.put("spring.application.name", "mock-payment-service");
        app.setDefaultProperties(props);
        app.run(args);
    }
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

@RestController
@RequestMapping("/payments")
@Slf4j
class MockPaymentController {
    
    private final RestTemplate restTemplate;
    
    public MockPaymentController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createPayment(@RequestBody Map<String, Object> request) {
        String orderId = (String) request.get("orderId");
        Double amount = ((Number) request.get("amount")).doubleValue();
        
        String paymentId = "pay_mock_" + UUID.randomUUID().toString().substring(0, 8);
        
        log.info("Mock payment created: {} for order: {} amount: {}", paymentId, orderId, amount);
        
        // Simulate async payment processing (3 seconds delay)
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(3000); // 3 second delay
                
                // Call webhook to notify payment success
                String webhookUrl = "http://localhost:8080/api/webhooks/payment";
                Map<String, Object> webhookPayload = new HashMap<>();
                webhookPayload.put("orderId", orderId);
                webhookPayload.put("paymentId", paymentId);
                webhookPayload.put("status", "SUCCESS");
                webhookPayload.put("amount", amount);
                
                log.info("Calling webhook for order: {}", orderId);
                restTemplate.postForEntity(webhookUrl, webhookPayload, Map.class);
                log.info("Webhook called successfully for order: {}", orderId);
                
            } catch (Exception e) {
                log.error("Error processing mock payment: {}", e.getMessage(), e);
            }
        });
        
        Map<String, Object> response = new HashMap<>();
        response.put("paymentId", paymentId);
        response.put("orderId", orderId);
        response.put("amount", amount);
        response.put("status", "PENDING");
        response.put("message", "Payment will be processed in 3 seconds");
        
        return ResponseEntity.ok(response);
    }
}
