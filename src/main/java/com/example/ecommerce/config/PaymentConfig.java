package com.example.ecommerce.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "payment")
public class PaymentConfig {
    
    private MockConfig mock = new MockConfig();
    private RazorpayConfig razorpay = new RazorpayConfig();
    
    @Data
    public static class MockConfig {
        private boolean enabled = true;
        private String serviceUrl = "http://localhost:8081";
    }
    
    @Data
    public static class RazorpayConfig {
        private boolean enabled = false;
        private String keyId;
        private String keySecret;
        private String webhookSecret;
    }
}
