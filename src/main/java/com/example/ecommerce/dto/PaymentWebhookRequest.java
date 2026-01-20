package com.example.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentWebhookRequest {
    
    private String orderId;
    private String paymentId;
    private String status; // SUCCESS, FAILED
    private Double amount;
    
    // For Razorpay webhook
    private String event;
    private RazorpayPayload payload;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RazorpayPayload {
        private RazorpayPayment payment;
        
        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class RazorpayPayment {
            private String id;
            private String order_id;
            private String status;
            private Integer amount;
        }
    }
}
